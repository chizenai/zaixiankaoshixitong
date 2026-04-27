package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.entity.OperationLog;
import com.exam.entity.RequestLog;
import com.exam.mapper.OperationLogMapper;
import com.exam.mapper.RequestLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LogService {
    
    private final OperationLogMapper operationLogMapper;
    private final RequestLogMapper requestLogMapper;
    
    public Result<Page<OperationLog>> getOperationLogPage(Integer pageNum, Integer pageSize,
                                                             String username, String module,
                                                             String operation, Integer status,
                                                             LocalDateTime startTime, LocalDateTime endTime) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(OperationLog::getUsername, username);
        }
        if (StringUtils.hasText(module)) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(operation)) {
            wrapper.like(OperationLog::getOperation, operation);
        }
        if (status != null) {
            wrapper.eq(OperationLog::getStatus, status);
        }
        if (startTime != null) {
            wrapper.ge(OperationLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(OperationLog::getCreateTime, endTime);
        }
        
        wrapper.orderByDesc(OperationLog::getCreateTime);
        
        return Result.success(operationLogMapper.selectPage(page, wrapper));
    }
    
    public Result<Page<RequestLog>> getRequestLogPage(Integer pageNum, Integer pageSize,
                                                         String requestUri, String requestMethod,
                                                         Integer responseStatus, String username,
                                                         LocalDateTime startTime, LocalDateTime endTime) {
        Page<RequestLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<RequestLog> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(requestUri)) {
            wrapper.like(RequestLog::getRequestUri, requestUri);
        }
        if (StringUtils.hasText(requestMethod)) {
            wrapper.eq(RequestLog::getRequestMethod, requestMethod);
        }
        if (responseStatus != null) {
            wrapper.eq(RequestLog::getResponseStatus, responseStatus);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(RequestLog::getUsername, username);
        }
        if (startTime != null) {
            wrapper.ge(RequestLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(RequestLog::getCreateTime, endTime);
        }
        
        wrapper.orderByDesc(RequestLog::getCreateTime);
        
        return Result.success(requestLogMapper.selectPage(page, wrapper));
    }
    
    public Result<Map<String, Object>> getLogStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<OperationLog> opWrapper = new LambdaQueryWrapper<>();
        opWrapper.ge(OperationLog::getCreateTime, LocalDateTime.now().minusDays(7));
        Long weekOperationCount = operationLogMapper.selectCount(opWrapper);
        stats.put("weekOperationCount", weekOperationCount);
        
        LambdaQueryWrapper<OperationLog> successWrapper = new LambdaQueryWrapper<>();
        successWrapper.ge(OperationLog::getCreateTime, LocalDateTime.now().minusDays(7))
                      .eq(OperationLog::getStatus, 1);
        Long successOperationCount = operationLogMapper.selectCount(successWrapper);
        stats.put("successOperationCount", successOperationCount);
        
        LambdaQueryWrapper<RequestLog> reqWrapper = new LambdaQueryWrapper<>();
        reqWrapper.ge(RequestLog::getCreateTime, LocalDateTime.now().minusDays(7));
        Long weekRequestCount = requestLogMapper.selectCount(reqWrapper);
        stats.put("weekRequestCount", weekRequestCount);
        
        LambdaQueryWrapper<RequestLog> errorWrapper = new LambdaQueryWrapper<>();
        errorWrapper.ge(RequestLog::getCreateTime, LocalDateTime.now().minusDays(7))
                    .ge(RequestLog::getResponseStatus, 400);
        Long errorRequestCount = requestLogMapper.selectCount(errorWrapper);
        stats.put("errorRequestCount", errorRequestCount);
        
        return Result.success(stats);
    }
    
    public Result<OperationLog> getOperationLogDetail(Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        return Result.success(log);
    }
    
    public Result<RequestLog> getRequestLogDetail(Long id) {
        RequestLog log = requestLogMapper.selectById(id);
        return Result.success(log);
    }
}
