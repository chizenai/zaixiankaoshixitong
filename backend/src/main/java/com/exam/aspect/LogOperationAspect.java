package com.exam.aspect;

import com.alibaba.fastjson2.JSON;
import com.exam.annotation.LogOperation;
import com.exam.entity.OperationLog;
import com.exam.mapper.OperationLogMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogOperationAspect {
    
    private final OperationLogMapper operationLogMapper;
    
    @Around("@annotation(com.exam.annotation.LogOperation)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable throwable = null;
        
        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            throwable = e;
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            saveLog(point, executionTime, result, throwable);
        }
    }
    
    private void saveLog(ProceedingJoinPoint point, long time, Object result, Throwable throwable) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();
            
            LogOperation logOperation = method.getAnnotation(LogOperation.class);
            if (logOperation == null) {
                return;
            }
            
            OperationLog operationLog = new OperationLog();
            
            operationLog.setModule(logOperation.module());
            operationLog.setOperation(logOperation.operation());
            operationLog.setMethod(point.getTarget().getClass().getName() + "." + signature.getName());
            operationLog.setTime(time);
            
            if (logOperation.saveParams()) {
                Object[] args = point.getArgs();
                try {
                    operationLog.setParams(Arrays.toString(args));
                } catch (Exception e) {
                    operationLog.setParams("参数无法序列化");
                }
            }
            
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setIp(getIpAddress(request));
                operationLog.setUserAgent(request.getHeader("User-Agent"));
            }
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
                operationLog.setUserId(user.getUserId());
                operationLog.setUsername(user.getUsername());
            }
            
            if (throwable != null) {
                operationLog.setStatus(0);
                operationLog.setErrorMsg(throwable.getMessage());
            } else {
                operationLog.setStatus(1);
            }
            
            operationLogMapper.insert(operationLog);
            
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage());
        }
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
