package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.entity.CounselorNote;
import com.attendance.entity.WarningConfig;
import com.attendance.service.WarningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warnings")
@RequiredArgsConstructor
public class WarningController {
    private final WarningService warningService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return Result.success(warningService.listWarnings(page, size, status));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        warningService.updateWarningStatus(id, body.get("status"));
        return Result.success("状态更新成功", null);
    }

    @GetMapping("/check")
    public Result<Map<String, Object>> check() {
        return Result.success(warningService.checkAndGenerateWarnings());
    }

    @GetMapping("/config")
    public Result<WarningConfig> getConfig() {
        return Result.success(warningService.getConfig());
    }

    @PostMapping("/config")
    public Result<Void> saveConfig(@RequestBody WarningConfig config) {
        warningService.saveConfig(config);
        return Result.success("配置保存成功", null);
    }

    @PostMapping("/notes")
    public Result<Void> addNote(@RequestBody CounselorNote note) {
        warningService.addNote(note);
        return Result.success("约谈记录添加成功", null);
    }

    @GetMapping("/notes/{studentId}")
    public Result<List<CounselorNote>> getNotesByStudent(@PathVariable Long studentId) {
        return Result.success(warningService.getNotesByStudent(studentId));
    }
}
