package com.sca.common.constant;

import java.util.Map;
import java.util.Set;

/**
 * 文件相关常量
 */
public final class FileConstant {

    private FileConstant() {}

    /** 支持的文档格式（扩展名） */
    public static final String[] SUPPORTED_DOCUMENT_EXTENSIONS = {
            "txt", "pdf", "doc", "docx", "md"
    };

    /** 最大上传文件大小: 10MB */
    public static final long MAX_UPLOAD_SIZE = 10 * 1024 * 1024;

    /** 数据存储根目录（相对路径，仅用于向后兼容） */
    public static final String DATA_ROOT_PATH = "CharacterPortrait/data";

    /**
     * 扩展名 → 允许的 MIME 类型白名单
     * 基于内容检测的 MIME 必须在此白名单中才能通过安全校验
     */
    public static final Map<String, Set<String>> EXTENSION_MIME_WHITELIST = Map.of(
            "txt", Set.of("text/plain"),
            "pdf", Set.of("application/pdf"),
            "doc", Set.of("application/msword"),
            "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            "md", Set.of("text/plain", "text/markdown", "text/x-markdown")
    );

    /** 默认禁用 MIME 类型（防止恶意文件伪装） */
    public static final Set<String> BLOCKED_MIME_TYPES = Set.of(
            "application/x-msdownload",       // .exe
            "application/x-sh",               // .sh
            "application/x-bat",              // .bat
            "application/x-powershell"        // .ps1
    );
}
