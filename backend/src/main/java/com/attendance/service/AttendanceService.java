package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.entity.AttendanceRecord;
import com.attendance.entity.Student;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.AttendanceRecordMapper;
import com.attendance.mapper.StudentMapper;
import com.attendance.mapper.CourseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final OperationLogService operationLogService;

    public PageResult<Map<String, Object>> list(int page, int size, Long studentId, Long courseId,
                                                 String status, String startDate, String endDate) {
        Page<Map<String, Object>> pageObj = new Page<>(page, size);
        attendanceRecordMapper.selectPageWithDetail(pageObj, studentId, courseId, status, startDate, endDate);
        return PageResult.of(pageObj.getTotal(), pageObj.getRecords());
    }

    public AttendanceRecord getById(Long id) {
        AttendanceRecord ar = attendanceRecordMapper.selectById(id);
        if (ar == null) throw new BusinessException("考勤记录不存在");
        return ar;
    }

    public void save(AttendanceRecord record) {
        if (record.getId() == null) {
            attendanceRecordMapper.insert(record);
            log.info("添加考勤记录: studentId={}, courseId={}", record.getStudentId(), record.getCourseId());
        } else {
            attendanceRecordMapper.updateById(record);
            log.info("修改考勤记录: id={}", record.getId());
        }
    }

    public void deleteById(Long id) {
        getById(id);
        attendanceRecordMapper.deleteById(id);
        log.info("删除考勤记录: id={}", id);
    }

    @Transactional
    public Map<String, Object> importFromExcel(MultipartFile file) throws IOException {
        log.info("开始批量导入考勤记录: filename={}", file.getOriginalFilename());
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        String batchNo = "BATCH-" + System.currentTimeMillis();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            // 跳过第一行表头
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String studentNo = getCellValue(row.getCell(0));
                    String courseNo  = getCellValue(row.getCell(1));
                    String dateStr   = getCellValue(row.getCell(2));
                    String status    = getCellValue(row.getCell(3));

                    if (studentNo.isBlank() || courseNo.isBlank() || dateStr.isBlank() || status.isBlank()) {
                        errors.add("第" + (i + 1) + "行：必填字段不能为空");
                        failCount++;
                        continue;
                    }
                    // 查找学生
                    var studentQ = new LambdaQueryWrapper<Student>().eq(Student::getStudentNo, studentNo);
                    Student student = studentMapper.selectOne(studentQ);
                    if (student == null) {
                        errors.add("第" + (i + 1) + "行：学生学号不存在 [" + studentNo + "]");
                        failCount++;
                        continue;
                    }
                    // 查找课程
                    var courseQ = new LambdaQueryWrapper<com.attendance.entity.Course>()
                            .eq(com.attendance.entity.Course::getCourseNo, courseNo);
                    var course = courseMapper.selectOne(courseQ);
                    if (course == null) {
                        errors.add("第" + (i + 1) + "行：课程编号不存在 [" + courseNo + "]");
                        failCount++;
                        continue;
                    }
                    // 状态合法性
                    if (!List.of("出勤", "迟到", "早退", "缺勤").contains(status)) {
                        errors.add("第" + (i + 1) + "行：考勤状态无效 [" + status + "]，允许值：出勤/迟到/早退/缺勤");
                        failCount++;
                        continue;
                    }
                    LocalDate date = LocalDate.parse(dateStr.trim());
                    AttendanceRecord record = new AttendanceRecord();
                    record.setStudentId(student.getId());
                    record.setCourseId(course.getId());
                    record.setAttendanceDate(date);
                    record.setAttendanceTime(date.atTime(8, 0));
                    record.setStatus(status.trim());
                    record.setImportBatch(batchNo);
                    attendanceRecordMapper.insert(record);
                    successCount++;
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：解析失败 - " + e.getMessage());
                    failCount++;
                }
            }
        }
        log.info("批量导入完成: success={}, fail={}", successCount, failCount);
        // 写入操作日志到数据库
        operationLogService.saveLog(null, "system", "批量导入",
                String.format("导入考勤记录: 文件=%s, 成功=%d, 失败=%d, 批次=%s",
                        file.getOriginalFilename(), successCount, failCount, batchNo),
                String.format("success=%d,fail=%d", successCount, failCount), 200);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("batchNo", batchNo);
        result.put("errors", errors);
        return result;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                yield String.valueOf((long) cell.getNumericCellValue());
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    public List<Map<String, Object>> getStatsByCourse(Long courseId, String startDate, String endDate) {
        return attendanceRecordMapper.selectStatsByCourse(courseId, startDate, endDate);
    }

    public List<Map<String, Object>> getStatsByStudent(Long studentId, Long courseId) {
        return attendanceRecordMapper.selectStatsByStudent(studentId, courseId);
    }
}
