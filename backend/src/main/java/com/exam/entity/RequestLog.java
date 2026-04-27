package com.exam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("request_log")
public class RequestLog implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String traceId;
    
    private String requestUri;
    
    private String requestMethod;
    
    private String requestParams;
    
    private String requestBody;
    
    private Integer responseStatus;
    
    private String responseBody;
    
    private Long executionTime;
    
    private String ip;
    
    private String userAgent;
    
    private Long userId;
    
    private String username;
    
    private String errorMsg;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
