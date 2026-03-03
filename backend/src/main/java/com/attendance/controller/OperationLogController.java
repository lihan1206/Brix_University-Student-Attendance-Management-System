package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 查询最近操作日志
     * GET /api/logs?module=批量导入&limit=20
     */
    @GetMapping
    public Result<?> listRecent(
            @RequestParam(required = false) String module,
            @RequestParam(defaultValue = "20") int limit) {
        return Result.success(operationLogService.listRecent(module, limit));
    }
}
