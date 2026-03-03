package com.attendance.service;

import com.attendance.entity.OperationLog;
import com.attendance.mapper.OperationLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogMapper operationLogMapper;

    /**
     * 异步写入操作日志（不阻塞主流程）
     */
    @Async
    public void saveLog(Long userId, String username, String module,
                        String operation, String params, Integer code) {
        try {
            OperationLog logEntry = new OperationLog();
            logEntry.setUserId(userId);
            logEntry.setUsername(username);
            logEntry.setModule(module);
            logEntry.setOperation(operation);
            logEntry.setRequestParams(params);
            logEntry.setResponseCode(code);
            logEntry.setCreatedAt(LocalDateTime.now());
            operationLogMapper.insert(logEntry);
        } catch (Exception e) {
            log.warn("写入操作日志失败: {}", e.getMessage());
        }
    }

    /**
     * 查询最近操作日志（按模块过滤）
     */
    public List<OperationLog> listRecent(String module, int limit) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .orderByDesc(OperationLog::getCreatedAt)
                .last("LIMIT " + limit);
        if (module != null && !module.isBlank()) {
            wrapper.eq(OperationLog::getModule, module);
        }
        return operationLogMapper.selectList(wrapper);
    }
}
