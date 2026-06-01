package com.sca.portrait.service;

import com.sca.portrait.model.entity.DocumentInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档处理服务接口
 */
public interface DocumentService {

    /**
     * 上传文档并解析
     */
    DocumentInfo upload(MultipartFile file);

    /**
     * 获取文档解析后的文本内容
     */
    String getDocumentContent(String documentId);

    /**
     * 删除文档
     */
    void deleteDocument(String documentId);
}
