package com.exam.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请登录"),
    FORBIDDEN(403, "没有权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    
    LOGIN_ERROR(1001, "用户名或密码错误"),
    USER_NOT_EXIST(1002, "用户不存在"),
    USER_DISABLED(1003, "用户已被禁用"),
    PASSWORD_ERROR(1004, "原密码错误"),
    
    TOKEN_INVALID(2001, "token无效"),
    TOKEN_EXPIRED(2002, "token已过期"),
    
    QUESTION_NOT_EXIST(3001, "题目不存在"),
    EXAM_NOT_EXIST(4001, "考试不存在"),
    EXAM_NOT_STARTED(4002, "考试未开始"),
    EXAM_ENDED(4003, "考试已结束"),
    EXAM_SUBMITTED(4004, "已提交考试，不可重复提交");
    
    private final Integer code;
    private final String message;
}
