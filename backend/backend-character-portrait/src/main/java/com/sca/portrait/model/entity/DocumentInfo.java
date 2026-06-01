package com.sca.portrait.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文档信息实体
 * 记录用户上传的文档元信息
 */
@Data
public class DocumentInfo {

    /** 文档唯一ID */
    private String id;

    /** 用户ID */
    private String userId;

    /** 原始文件名 */
    private String originalFileName;

    /** 存储后的文件名 */
    private String storedFileName;

    /** 文件类型（扩展名） */
    private String fileType;

    /** 文件大小（字节） */
    private long fileSize;

    /** 解析后的文本内容 */
    private String parsedContent;

    /** 上传时间 */
    private LocalDateTime uploadTime;
}
