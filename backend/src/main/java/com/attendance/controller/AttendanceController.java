package com.attendance.controller;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.entity.AttendanceRecord;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService attendanceService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(attendanceService.list(page, size, studentId, courseId, status, startDate, endDate));
    }

    @GetMapping("/{id}")
    public Result<AttendanceRecord> getById(@PathVariable Long id) {
        return Result.success(attendanceService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody AttendanceRecord record) {
        attendanceService.save(record);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AttendanceRecord record) {
        record.setId(id);
        attendanceService.save(record);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attendanceService.deleteById(id);
        return Result.success("删除成功", null);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.error("仅支持 .xlsx 或 .xls 格式的文件");
        }
        try {
            Map<String, Object> result = attendanceService.importFromExcel(file);
            return Result.success("导入完成", result);
        } catch (Exception e) {
            log.error("Excel导入失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics/course")
    public Result<List<Map<String, Object>>> statsByCourse(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(attendanceService.getStatsByCourse(courseId, startDate, endDate));
    }

    @GetMapping("/statistics/student")
    public Result<List<Map<String, Object>>> statsByStudent(
            @RequestParam Long studentId,
            @RequestParam(required = false) Long courseId) {
        return Result.success(attendanceService.getStatsByStudent(studentId, courseId));
    }
}
