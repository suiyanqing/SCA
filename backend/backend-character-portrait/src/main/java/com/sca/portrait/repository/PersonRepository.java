package com.sca.portrait.repository;

import com.sca.common.util.JsonUtil;
import com.sca.portrait.config.FileStorageConfig;
import com.sca.portrait.model.entity.PersonProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 人物画像数据仓储
 * MVP阶段使用JSON文件存储，后期迁移到数据库
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class PersonRepository {

    private final FileStorageConfig fileStorageConfig;

    /**
     * 保存人物画像
     */
    public PersonProfile save(PersonProfile profile) {
        if (profile.getId() == null || profile.getId().isEmpty()) {
            profile.setId(UUID.randomUUID().toString());
        }
        try {
            Path filePath = getFilePath(profile.getId());
            Files.createDirectories(filePath.getParent());
            String json = JsonUtil.toJson(profile);
            Files.writeString(filePath, json);
            log.info("人物画像已保存: id={}, path={}", profile.getId(), filePath);
            return profile;
        } catch (IOException e) {
            log.error("保存人物画像失败: id={}", profile.getId(), e);
            throw new RuntimeException("保存人物画像失败", e);
        }
    }

    /**
     * 根据ID查询人物画像
     */
    public Optional<PersonProfile> findById(String id) {
        try {
            Path filePath = getFilePath(id);
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            String json = Files.readString(filePath);
            return Optional.of(JsonUtil.fromJson(json, PersonProfile.class));
        } catch (IOException e) {
            log.error("读取人物画像失败: id={}", id, e);
            return Optional.empty();
        }
    }

    /**
     * 查询所有人物画像列表
     */
    public List<PersonProfile> findAll() {
        try {
            Path dir = fileStorageConfig.getPersonsDir();
            if (!Files.exists(dir)) {
                return List.of();
            }
            try (Stream<Path> files = Files.list(dir)) {
                return files
                        .filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".json"))
                        .map(this::readFromFile)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .sorted(Comparator.comparing(PersonProfile::getCreateTime).reversed())
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            log.error("查询人物画像列表失败", e);
            return List.of();
        }
    }

    /**
     * 删除人物画像
     */
    public boolean deleteById(String id) {
        try {
            Path filePath = getFilePath(id);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("删除人物画像失败: id={}", id, e);
            return false;
        }
    }

    // ===== 私有方法 =====

    private Path getFilePath(String id) {
        return fileStorageConfig.getPersonsDir().resolve(id + ".json");
    }

    private Optional<PersonProfile> readFromFile(Path filePath) {
        try {
            String json = Files.readString(filePath);
            return Optional.of(JsonUtil.fromJson(json, PersonProfile.class));
        } catch (IOException e) {
            log.error("读取文件失败: {}", filePath, e);
            return Optional.empty();
        }
    }
}
