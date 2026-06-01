package com.sca.portrait.controller;

import com.sca.common.constant.ApiConstant;
import com.sca.common.exception.BusinessException;
import com.sca.common.exception.ErrorCode;
import com.sca.common.model.ApiResponse;
import com.sca.portrait.model.entity.DocumentInfo;
import com.sca.portrait.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档上传控制器
 * 支持上传简历、文档等，用于辅助生成人物画像
 */
@Tag(name = "文档管理", description = "文档上传和解析接口")
@RestController
@RequestMapping(ApiConstant.API_PREFIX + "/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @Operation(summary = "上传文档")
    @PostMapping("/upload")
    public ApiResponse<DocumentInfo> upload(@RequestParam("file") MultipartFile file) {
        // 基础校验：空文件拦截
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "上传文件不能为空");
        }
        DocumentInfo docInfo = documentService.upload(file);
        return ApiResponse.success("文档上传成功", docInfo);
    }

    @Operation(summary = "获取文档解析内容")
    @GetMapping("/{documentId}/content")
    public ApiResponse<String> getContent(@PathVariable String documentId) {
        String content = documentService.getDocumentContent(documentId);
        return ApiResponse.success(content);
    }

    @Operation(summary = "删除文档")
    @DeleteMapping("/{documentId}")
    public ApiResponse<Void> deleteDocument(@PathVariable String documentId) {
        documentService.deleteDocument(documentId);
        return ApiResponse.success("文档已删除", null);
    }
}
