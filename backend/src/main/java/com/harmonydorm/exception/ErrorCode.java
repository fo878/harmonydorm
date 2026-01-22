package com.harmonydorm.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // 通用错误码
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误码
    USER_NOT_FOUND(1001, "用户不存在"),
    INVALID_PASSWORD(1002, "密码错误"),
    USER_ALREADY_EXISTS(1003, "用户已存在"),
    INVALID_TOKEN(1004, "Token 无效或已过期"),

    DORMITORY_NOT_FOUND(2001, "宿舍不存在"),
    DORMITORY_ALREADY_EXISTS(2002, "宿舍已存在"),

    STUDENT_NOT_FOUND(3001, "学生不存在"),
    STUDENT_ALREADY_EXISTS(3002, "学生已存在"),

    RULE_NOT_FOUND(4001, "扣分规则不存在"),
    RULE_ALREADY_EXISTS(4002, "扣分规则已存在"),
    RULE_IS_ACTIVE(4003, "扣分规则正在使用中，无法删除"),

    RECORD_NOT_FOUND(5001, "扣分记录不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
