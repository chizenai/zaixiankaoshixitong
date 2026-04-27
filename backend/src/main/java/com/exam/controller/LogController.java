package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.entity.OperationLog;
import com.exam.entity.RequestLog;
import com.exam.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/log")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class LogController {
    
    private final LogService logService;
    
    @GetMapping("/operation")
    public Result<Page<OperationLog>> getOperationLogPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return logService.getOperationLogPage(pageNum, pageSize, username, module, operation, status, startTime, endTime);
    }
    
    @GetMapping("/operation/{id}")
    public Result<OperationLog> getOperationLogDetail(@PathVariable Long id) {
        return logService.getOperationLogDetail(id);
    }
    
    @GetMapping("/request")
    public Result<Page<RequestLog>> getRequestLogPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String requestUri,
            @RequestParam(required = false) String requestMethod,
            @RequestParam(required = false) Integer responseStatus,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return logService.getRequestLogPage(pageNum, pageSize, requestUri, requestMethod, responseStatus, username, startTime, endTime);
    }
    
    @GetMapping("/request/{id}")
    public Result<RequestLog> getRequestLogDetail(@PathVariable Long id) {
        return logService.getRequestLogDetail(id);
    }
    
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getLogStatistics() {
        return logService.getLogStatistics();
    }
}
