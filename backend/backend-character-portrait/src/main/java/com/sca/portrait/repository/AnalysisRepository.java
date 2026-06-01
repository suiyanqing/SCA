package com.sca.portrait.repository;

import com.sca.common.util.JsonUtil;
import com.sca.portrait.config.FileStorageConfig;
import com.sca.portrait.model.entity.AnalysisResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

/**
 * 分析结果数据仓储
 * MVP阶段使用JSON文件存储
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class AnalysisRepository {

    private final FileStorageConfig fileStorageConfig;

    /**
     * 保存分析结果
     */
    public AnalysisResult save(AnalysisResult result) {
        if (result.getId() == null || result.getId().isEmpty()) {
            result.setId(UUID.randomUUID().toString());
        }
        try {
            Path filePath = getFilePath(result.getId());
            Files.createDirectories(filePath.getParent());
            String json = JsonUtil.toJson(result);
            Files.writeString(filePath, json);
            log.info("分析结果已保存: id={}", result.getId());
            return result;
        } catch (IOException e) {
            log.error("保存分析结果失败: id={}", result.getId(), e);
            throw new RuntimeException("保存分析结果失败", e);
        }
    }

    /**
     * 根据分析ID查询
     */
    public Optional<AnalysisResult> findById(String id) {
        try {
            Path filePath = getFilePath(id);
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            String json = Files.readString(filePath);
            return Optional.of(JsonUtil.fromJson(json, AnalysisResult.class));
        } catch (IOException e) {
            log.error("读取分析结果失败: id={}", id, e);
            return Optional.empty();
        }
    }

    /**
     * 查询某个人物的分析结果（返回最新的一条）
     */
    public Optional<AnalysisResult> findLatestByPersonId(String personId) {
        try {
            Path dir = fileStorageConfig.getAnalysesDir();
            if (!Files.exists(dir)) {
                return Optional.empty();
            }
            try (var files = Files.list(dir)) {
                return files
                        .filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".json"))
                        .map(this::readFromFile)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .filter(r -> personId.equals(r.getPersonId()))
                        .max((a, b) -> a.getAnalysisTime().compareTo(b.getAnalysisTime()));
            }
        } catch (IOException e) {
            log.error("查询分析结果失败: personId={}", personId, e);
            return Optional.empty();
        }
    }

    private Path getFilePath(String id) {
        return fileStorageConfig.getAnalysesDir().resolve(id + ".json");
    }

    private Optional<AnalysisResult> readFromFile(Path filePath) {
        try {
            String json = Files.readString(filePath);
            return Optional.of(JsonUtil.fromJson(json, AnalysisResult.class));
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
