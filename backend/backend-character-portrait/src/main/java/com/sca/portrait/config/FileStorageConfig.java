package com.sca.portrait.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件存储配置
 * <p>
 * 安全策略：
 * 1. 启动时解析为绝对路径，防止工作目录切换导致数据丢失
 * 2. 所有子路径通过 {@link #resolveSecure} 方法解析，防止路径遍历攻击
 */
@Slf4j
@Getter
@Configuration
public class FileStorageConfig {

    @Value("${app.file-storage.base-dir:CharacterPortrait/data}")
    private String baseDir;

    /** 绝对路径 - 人物画像存储目录 */
    private Path personsDir;
    /** 绝对路径 - 分析结果存储目录 */
    private Path analysesDir;
    /** 绝对路径 - 文件上传存储目录 */
    private Path uploadsDir;
    /** 绝对路径 - 存储根目录（归一化后的绝对路径） */
    private Path basePath;

    @PostConstruct
    public void init() throws IOException {
        // 解析为绝对路径并归一化（消除 .. . 等）
        this.basePath = Paths.get(baseDir).toAbsolutePath().normalize();

        personsDir = basePath.resolve("persons").normalize();
        analysesDir = basePath.resolve("analyses").normalize();
        uploadsDir = basePath.resolve("uploads").normalize();

        // 确保所有目录存在
        Files.createDirectories(personsDir);
        Files.createDirectories(analysesDir);
        Files.createDirectories(uploadsDir);

        log.info("文件存储根目录: {}", basePath.toAbsolutePath());
    }

    /**
     * 安全路径解析 - 防止路径遍历攻击
     * <p>
     * 将子路径片段拼接后，验证结果路径确实在 basePath 之下。
     * 如果检测到路径遍历企图，抛出 SecurityException。
     *
     * @param baseDir     基准目录（必须是已 normalised 的绝对路径）
     * @param subSegments 子路径片段
     * @return 安全的绝对路径
     * @throws SecurityException 如果结果路径不在基准目录之内
     */
    public static Path resolveSecure(Path baseDir, String... subSegments) {
        Path resolved = baseDir;
        for (String segment : subSegments) {
            resolved = resolved.resolve(segment);
        }
        resolved = resolved.normalize();

        // 防止路径遍历：结果路径必须位于 baseDir 之下
        if (!resolved.startsWith(baseDir)) {
            throw new SecurityException(
                    "路径遍历攻击被拦截: baseDir=" + baseDir + ", requested=" + String.join("/", subSegments));
        }
        return resolved;
    }
}
