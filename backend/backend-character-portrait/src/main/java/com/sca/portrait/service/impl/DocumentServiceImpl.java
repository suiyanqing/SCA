package com.sca.portrait.service.impl;

import com.sca.common.constant.ApiConstant;
import com.sca.common.constant.FileConstant;
import com.sca.common.exception.BusinessException;
import com.sca.common.exception.ErrorCode;
import com.sca.common.util.FileUtil;
import com.sca.portrait.config.FileStorageConfig;
import com.sca.portrait.model.entity.DocumentInfo;
import com.sca.portrait.repository.DocumentRepository;
import com.sca.portrait.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 文档处理服务实现
 * <p>
 * 安全策略：
 * 1. 上传时进行双重校验——扩展名校验 + 内容 MIME 检测（Tika）
 * 2. 文件名安全过滤，防止路径遍历
 * 3. 删除时先删记录再删文件，保证数据一致性
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final FileStorageConfig fileStorageConfig;

    @Override
    public DocumentInfo upload(MultipartFile file) {
        // ===== 第一层：基础校验 =====
        validateFileBasics(file);

        String originalName = FileUtil.extractSafeFilename(file.getOriginalFilename());
        String ext = FileUtil.getExtension(originalName);

        // ===== 第二层：内容 MIME 检测（防止扩展名伪装） =====
        try {
            validateFileMimeType(file.getBytes(), ext, originalName);
        } catch (IOException e) {
            log.error("MIME类型检测失败: {}", originalName, e);
            throw new BusinessException(ErrorCode.FILE_READ_ERROR, "无法读取文件内容");
        }

        // ===== 保存文件 =====
        String storedName = generateStoredName(ext);
        Path targetPath = FileStorageConfig.resolveSecure(
                fileStorageConfig.getUploadsDir(), storedName);

        try {
            Files.createDirectories(targetPath.getParent());
            file.transferTo(targetPath.toFile());

            // 二次确认：已落盘文件的 MIME 类型
            String actualMime = FileUtil.detectMimeType(targetPath);
            if (!FileUtil.isExtensionMatchMimeType(ext, actualMime)) {
                // 落盘校验失败，清理已保存文件
                Files.deleteIfExists(targetPath);
                throw new BusinessException(ErrorCode.FILE_FORMAT_ERROR,
                        String.format("文件内容与扩展名不匹配: 扩展名=%s, 实际类型=%s", ext, actualMime));
            }

            // 解析并保存
            String content = FileUtil.readString(targetPath);
            DocumentInfo docInfo = buildDocumentInfo(originalName, storedName, ext,
                    file.getSize(), content);
            DocumentInfo saved = documentRepository.save(docInfo);

            log.info("文档上传成功: id={}, name={}, mime={}", saved.getId(), originalName, actualMime);
            return saved;

        } catch (IOException e) {
            log.error("文件上传失败: {}", originalName, e);
            // 清理可能的残留文件
            try { Files.deleteIfExists(targetPath); } catch (IOException ignored) { /* ignore */ }
            throw new BusinessException(ErrorCode.FILE_UPLOAD_ERROR, "文件上传失败");
        }
    }

    @Override
    public String getDocumentContent(String documentId) {
        DocumentInfo docInfo = documentRepository.findById(documentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "文档不存在"));
        return docInfo.getParsedContent();
    }

    @Override
    public void deleteDocument(String documentId) {
        DocumentInfo docInfo = documentRepository.findById(documentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "文档不存在"));

        // 先删除数据库记录（保证数据一致性）
        boolean deleted = documentRepository.deleteById(documentId);
        if (!deleted) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "删除文档记录失败");
        }

        // 再删除物理文件（失败不影响已删除的记录，由定时清理任务兜底）
        try {
            Path filePath = FileStorageConfig.resolveSecure(
                    fileStorageConfig.getUploadsDir(), docInfo.getStoredFileName());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("删除文档物理文件失败（记录已删除，文件残留）: id={}, file={}",
                    documentId, docInfo.getStoredFileName(), e);
        }
    }

    // ==================== 私有方法（单一职责） ====================

    /**
     * 基础校验：空文件、扩展名、文件大小
     */
    private void validateFileBasics(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件名为空");
        }
        if (!FileUtil.isSupportedDocumentFormat(originalName)) {
            throw new BusinessException(ErrorCode.FILE_FORMAT_ERROR,
                    "不支持的文件格式，仅支持: txt, pdf, doc, docx, md");
        }
        if (file.getSize() > FileConstant.MAX_UPLOAD_SIZE) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE,
                    "文件大小不能超过 " + (FileConstant.MAX_UPLOAD_SIZE / 1024 / 1024) + " MB");
        }
    }

    /**
     * MIME 类型安全校验：基于文件字节内容的真实类型检测
     */
    private void validateFileMimeType(byte[] fileBytes, String ext, String filename) {
        // 使用 Tika 基于内容检测真实 MIME 类型
        String detectedMime = FileUtil.detectMimeType(fileBytes, filename);
        log.debug("文件 MIME 检测: name={}, ext={}, detectedMime={}", filename, ext, detectedMime);

        // 检查是否在禁用列表中
        if (FileUtil.isBlockedMimeType(detectedMime)) {
            throw new BusinessException(ErrorCode.FILE_FORMAT_ERROR,
                    "检测到禁止上传的文件类型: " + detectedMime);
        }

        // 检查 MIME 类型是否与扩展名匹配
        if (!FileUtil.isExtensionMatchMimeType(ext, detectedMime)) {
            throw new BusinessException(ErrorCode.FILE_FORMAT_ERROR,
                    String.format("文件内容与扩展名不匹配: 扩展名=.%s, 检测类型=%s", ext, detectedMime));
        }
    }

    /**
     * 生成安全的存储文件名：UUID + 扩展名
     */
    private String generateStoredName(String ext) {
        return UUID.randomUUID().toString() + "." + ext;
    }

    /**
     * 构建文档信息实体
     */
    private DocumentInfo buildDocumentInfo(String originalName, String storedName,
                                           String fileType, long fileSize, String content) {
        DocumentInfo docInfo = new DocumentInfo();
        docInfo.setUserId(ApiConstant.DEFAULT_USER_ID);
        docInfo.setOriginalFileName(originalName);
        docInfo.setStoredFileName(storedName);
        docInfo.setFileType(fileType);
        docInfo.setFileSize(fileSize);
        docInfo.setParsedContent(content);
        docInfo.setUploadTime(LocalDateTime.now());
        return docInfo;
    }
}
