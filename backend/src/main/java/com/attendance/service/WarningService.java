package com.attendance.service;

import com.attendance.entity.AbsenceWarning;
import com.attendance.entity.CounselorNote;
import com.attendance.entity.WarningConfig;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarningService {
    private final AbsenceWarningMapper warningMapper;
    private final CounselorNoteMapper noteMapper;
    private final WarningConfigMapper configMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final StudentMapper studentMapper;

    public Map<String, Object> listWarnings(int page, int size, String status) {
        LambdaQueryWrapper<AbsenceWarning> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(AbsenceWarning::getStatus, status);
        }
        wrapper.orderByDesc(AbsenceWarning::getCreatedAt);
        Page<AbsenceWarning> pageObj = new Page<>(page, size);
        warningMapper.selectPage(pageObj, wrapper);

        // 补充学生姓名
        List<Map<String, Object>> records = pageObj.getRecords().stream().map(w -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", w.getId());
            map.put("studentId", w.getStudentId());
            map.put("courseId", w.getCourseId());
            map.put("warningType", w.getWarningType());
            map.put("count", w.getCount());
            map.put("threshold", w.getThreshold());
            map.put("status", w.getStatus());
            map.put("createdAt", w.getCreatedAt());
            var student = studentMapper.selectById(w.getStudentId());
            if (student != null) {
                map.put("studentName", student.getName());
                map.put("studentNo", student.getStudentNo());
                map.put("className", student.getClassName());
            }
            return map;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("total", pageObj.getTotal());
        result.put("records", records);
        return result;
    }

    public void updateWarningStatus(Long id, String status) {
        AbsenceWarning warning = warningMapper.selectById(id);
        if (warning == null) throw new BusinessException("预警记录不存在");
        warning.setStatus(status);
        warningMapper.updateById(warning);
        log.info("更新预警状态: id={}, status={}", id, status);
    }

    public WarningConfig getConfig() {
        List<WarningConfig> configs = configMapper.selectList(
                new LambdaQueryWrapper<WarningConfig>().isNull(WarningConfig::getCourseId));
        return configs.isEmpty() ? new WarningConfig() : configs.get(0);
    }

    public void saveConfig(WarningConfig config) {
        if (config.getId() == null) {
            configMapper.insert(config);
        } else {
            configMapper.updateById(config);
        }
        log.info("保存预警配置: absenceThreshold={}", config.getAbsenceThreshold());
    }

    public Map<String, Object> checkAndGenerateWarnings() {
        int generated = 0;
        WarningConfig config = getConfig();
        int absenceThreshold = config.getAbsenceThreshold() != null ? config.getAbsenceThreshold() : 3;
        int lateThreshold = config.getLateThreshold() != null ? config.getLateThreshold() : 5;

        // 统计每个学生的缺勤次数
        var absenceStats = attendanceRecordMapper.selectStatsByCourse(null, null, null);
        for (Map<String, Object> stat : absenceStats) {
            Long studentId = ((Number) stat.get("student_id")).longValue();
            int absentCount = stat.get("absent_count") != null ? ((Number) stat.get("absent_count")).intValue() : 0;
            int lateCount = stat.get("late_count") != null ? ((Number) stat.get("late_count")).intValue() : 0;

            if (absentCount >= absenceThreshold) {
                // 检查是否已存在待处理预警
                long existing = warningMapper.selectCount(new LambdaQueryWrapper<AbsenceWarning>()
                        .eq(AbsenceWarning::getStudentId, studentId)
                        .eq(AbsenceWarning::getWarningType, "缺勤预警")
                        .eq(AbsenceWarning::getStatus, "待处理"));
                if (existing == 0) {
                    AbsenceWarning w = new AbsenceWarning();
                    w.setStudentId(studentId);
                    w.setWarningType("缺勤预警");
                    w.setCount(absentCount);
                    w.setThreshold(absenceThreshold);
                    w.setStatus("待处理");
                    warningMapper.insert(w);
                    generated++;
                    log.info("生成缺勤预警: studentId={}, count={}", studentId, absentCount);
                }
            }
            if (lateCount >= lateThreshold) {
                long existing = warningMapper.selectCount(new LambdaQueryWrapper<AbsenceWarning>()
                        .eq(AbsenceWarning::getStudentId, studentId)
                        .eq(AbsenceWarning::getWarningType, "迟到预警")
                        .eq(AbsenceWarning::getStatus, "待处理"));
                if (existing == 0) {
                    AbsenceWarning w = new AbsenceWarning();
                    w.setStudentId(studentId);
                    w.setWarningType("迟到预警");
                    w.setCount(lateCount);
                    w.setThreshold(lateThreshold);
                    w.setStatus("待处理");
                    warningMapper.insert(w);
                    generated++;
                }
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("generated", generated);
        result.put("message", "检查完成，新生成 " + generated + " 条预警");
        return result;
    }

    public void addNote(CounselorNote note) {
        noteMapper.insert(note);
        // 更新预警状态为已处理
        if (note.getWarningId() != null) {
            AbsenceWarning w = warningMapper.selectById(note.getWarningId());
            if (w != null) {
                w.setStatus("已处理");
                warningMapper.updateById(w);
            }
        }
        log.info("添加约谈记录: studentId={}", note.getStudentId());
    }

    public List<CounselorNote> getNotesByStudent(Long studentId) {
        return noteMapper.selectList(new LambdaQueryWrapper<CounselorNote>()
                .eq(CounselorNote::getStudentId, studentId)
                .orderByDesc(CounselorNote::getCreatedAt));
    }
}
