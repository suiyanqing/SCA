package com.sca.common.exception;

import lombok.Getter;

/**
 * 统一错误码定义
 */
@Getter
public enum ErrorCode {

    // 通用错误 1xxx
    SUCCESS(0, "操作成功"),
    SYSTEM_ERROR(1000, "系统内部错误"),
    PARAM_ERROR(1001, "参数校验失败"),
    NOT_FOUND(1002, "资源不存在"),

    // 文件相关 2xxx
    FILE_UPLOAD_ERROR(2000, "文件上传失败"),
    FILE_FORMAT_ERROR(2001, "不支持的文件格式"),
    FILE_TOO_LARGE(2002, "文件大小超过限制"),
    FILE_READ_ERROR(2003, "文件读取失败"),

    // 人物画像相关 3xxx
    PERSON_NOT_FOUND(3000, "人物画像不存在"),
    PERSON_CREATE_ERROR(3001, "人物画像创建失败"),

    // 分析评价相关 4xxx
    ANALYSIS_ERROR(4000, "分析评价失败"),
    ANALYSIS_NOT_FOUND(4001, "分析结果不存在"),

    // LLM相关 5xxx
    LLM_CALL_ERROR(5000, "AI模型调用失败"),
    LLM_TIMEOUT(5001, "AI模型响应超时"),
    LLM_CONFIG_ERROR(5002, "AI模型配置错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
