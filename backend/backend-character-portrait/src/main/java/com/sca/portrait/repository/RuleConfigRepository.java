package com.sca.portrait.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sca.portrait.config.FileStorageConfig;
import com.sca.portrait.model.entity.RuleConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 规则配置仓库
 * <p>
 * 将 RuleConfig 序列化到 rules-config.json 文件。
 * 路径：{baseDir}/rules/rules-config.json
 */
@Slf4j
@Repository
public class RuleConfigRepository {

    private final FileStorageConfig storageConfig;
    private final ObjectMapper objectMapper;
    private Path rulesDir;
    private Path configFilePath;

    public RuleConfigRepository(FileStorageConfig storageConfig, ObjectMapper objectMapper) {
        this.storageConfig = storageConfig;
        this.objectMapper = objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @PostConstruct
    public void init() throws IOException {
        this.rulesDir = FileStorageConfig.resolveSecure(storageConfig.getBasePath(), "rules");
        Files.createDirectories(rulesDir);
        this.configFilePath = rulesDir.resolve("rules-config.json");
        log.info("规则配置目录: {}", rulesDir.toAbsolutePath());
    }

    /**
     * 读取规则配置。如果文件不存在，返回 null。
     */
    public RuleConfig load() {
        if (!Files.exists(configFilePath)) {
            return null;
        }
        try {
            return objectMapper.readValue(configFilePath.toFile(), RuleConfig.class);
        } catch (IOException e) {
            log.error("读取规则配置文件失败: {}", configFilePath, e);
            return null;
        }
    }

    /**
     * 保存规则配置。
     */
    public void save(RuleConfig config) {
        try {
            objectMapper.writeValue(configFilePath.toFile(), config);
            log.info("规则配置已保存: {}", configFilePath);
        } catch (IOException e) {
            log.error("保存规则配置文件失败: {}", configFilePath, e);
            throw new RuntimeException("保存规则配置失败", e);
        }
    }

    /**
     * 获取配置文件路径。
     */
    public Path getConfigFilePath() {
        return configFilePath;
    }
}
