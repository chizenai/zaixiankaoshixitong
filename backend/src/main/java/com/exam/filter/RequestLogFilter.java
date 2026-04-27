package com.exam.filter;

import com.alibaba.fastjson2.JSON;
import com.exam.entity.RequestLog;
import com.exam.mapper.RequestLogMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class RequestLogFilter extends OncePerRequestFilter {
    
    private final RequestLogMapper requestLogMapper;
    
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    
    private static final String[] EXCLUDE_PATTERNS = {
        "/api/auth/login",
        "/api/auth/logout",
        "/api/auth/register",
        "/api/upload/**",
        "/api/files/**",
        "/favicon.ico",
        "/error"
    };
    
    private static final int MAX_BODY_LENGTH = 4000;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        
        String requestUri = request.getRequestURI();
        
        for (String pattern : EXCLUDE_PATTERNS) {
            if (pathMatcher.match(pattern, requestUri)) {
                filterChain.doFilter(request, response);
                return;
            }
        }
        
        if (!requestUri.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        long startTime = System.currentTimeMillis();
        
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        
        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            saveRequestLog(requestWrapper, responseWrapper, traceId, executionTime);
            responseWrapper.copyBodyToResponse();
        }
    }
    
    private void saveRequestLog(ContentCachingRequestWrapper request,
                                 ContentCachingResponseWrapper response,
                                 String traceId,
                                 long executionTime) {
        try {
            RequestLog requestLog = new RequestLog();
            
            requestLog.setTraceId(traceId);
            requestLog.setRequestUri(request.getRequestURI());
            requestLog.setRequestMethod(request.getMethod());
            requestLog.setExecutionTime(executionTime);
            requestLog.setResponseStatus(response.getStatus());
            
            String queryString = request.getQueryString();
            if (StringUtils.hasText(queryString)) {
                requestLog.setRequestParams(queryString);
            }
            
            byte[] requestBody = request.getContentAsByteArray();
            if (requestBody.length > 0) {
                String bodyStr = new String(requestBody, request.getCharacterEncoding() != null ? 
                    request.getCharacterEncoding() : StandardCharsets.UTF_8.name());
                if (bodyStr.length() > MAX_BODY_LENGTH) {
                    bodyStr = bodyStr.substring(0, MAX_BODY_LENGTH) + "...";
                }
                requestLog.setRequestBody(bodyStr);
            }
            
            byte[] responseBody = response.getContentAsByteArray();
            if (responseBody.length > 0) {
                String bodyStr = new String(responseBody, response.getCharacterEncoding() != null ?
                    response.getCharacterEncoding() : StandardCharsets.UTF_8.name());
                if (bodyStr.length() > MAX_BODY_LENGTH) {
                    bodyStr = bodyStr.substring(0, MAX_BODY_LENGTH) + "...";
                }
                requestLog.setResponseBody(bodyStr);
            }
            
            requestLog.setIp(getIpAddress(request));
            requestLog.setUserAgent(request.getHeader("User-Agent"));
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
                requestLog.setUserId(user.getUserId());
                requestLog.setUsername(user.getUsername());
            }
            
            requestLog.setCreateTime(LocalDateTime.now());
            
            requestLogMapper.insert(requestLog);
            
        } catch (Exception e) {
            log.error("保存请求日志失败: {}", e.getMessage());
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
