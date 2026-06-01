package com.sca.portrait.repository;

import com.sca.common.util.JsonUtil;
import com.sca.portrait.config.FileStorageConfig;
import com.sca.portrait.model.entity.DocumentInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

/**
 * 文档信息仓储
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DocumentRepository {

    private final FileStorageConfig fileStorageConfig;

    public DocumentInfo save(DocumentInfo docInfo) {
        if (docInfo.getId() == null || docInfo.getId().isEmpty()) {
            docInfo.setId(UUID.randomUUID().toString());
        }
        try {
            Path filePath = getFilePath(docInfo.getId());
            Files.createDirectories(filePath.getParent());
            String json = JsonUtil.toJson(docInfo);
            Files.writeString(filePath, json);
            return docInfo;
        } catch (IOException e) {
            log.error("保存文档信息失败: id={}", docInfo.getId(), e);
            throw new RuntimeException("保存文档信息失败", e);
        }
    }

    public Optional<DocumentInfo> findById(String id) {
        try {
            Path filePath = getFilePath(id);
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            String json = Files.readString(filePath);
            return Optional.of(JsonUtil.fromJson(json, DocumentInfo.class));
        } catch (IOException e) {
            log.error("读取文档信息失败: id={}", id, e);
            return Optional.empty();
        }
    }

    public boolean deleteById(String id) {
        try {
            return Files.deleteIfExists(getFilePath(id));
        } catch (IOException e) {
            log.error("删除文档信息失败: id={}", id, e);
            return false;
        }
    }

    private Path getFilePath(String id) {
        return fileStorageConfig.getUploadsDir().resolve(id + ".json");
    }
}
