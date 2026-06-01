package com.sca.common.util;

import com.sca.common.constant.FileConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;

/**
 * 文件工具类 - 提供文件读写、MIME类型检测等通用操作
 */
@Slf4j
public final class FileUtil {

    private static final Tika TIKA = new Tika();

    private FileUtil() {}

    /**
     * 读取文件内容为字符串
     */
    public static String readString(Path path) throws IOException {
        return Files.readString(path);
    }

    /**
     * 将字符串写入文件
     */
    public static void writeString(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content);
    }

    /**
     * 复制文件
     */
    public static void copy(Path source, Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * 删除文件（静默，不存在返回false）
     */
    public static boolean deleteIfExists(Path path) throws IOException {
        return Files.deleteIfExists(path);
    }

    /**
     * 获取文件扩展名（小写）
     */
    public static String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 判断是否为支持的文档格式（基于扩展名）
     */
    public static boolean isSupportedDocumentFormat(String filename) {
        String ext = getExtension(filename);
        return "txt".equals(ext) || "pdf".equals(ext)
                || "doc".equals(ext) || "docx".equals(ext)
                || "md".equals(ext);
    }

    /**
     * 基于文件内容检测 MIME 类型（使用 Apache Tika）
     *
     * @param filePath 文件路径
     * @return 检测到的 MIME 类型字符串，如 "application/pdf"
     */
    public static String detectMimeType(Path filePath) throws IOException {
        try (InputStream in = Files.newInputStream(filePath)) {
            return TIKA.detect(in, filePath.getFileName().toString());
        }
    }

    /**
     * 基于字节内容检测 MIME 类型
     *
     * @param bytes    文件字节内容
     * @param filename 原始文件名（辅助检测）
     * @return 检测到的 MIME 类型字符串
     */
    public static String detectMimeType(byte[] bytes, String filename) {
        return TIKA.detect(bytes, filename);
    }

    /**
     * 校验 MIME 类型是否在扩展名对应的白名单中
     *
     * @param extension 文件扩展名（小写）
     * @param mimeType  实际检测到的 MIME 类型
     * @return true 表示 MIME 类型合法
     */
    public static boolean isExtensionMatchMimeType(String extension, String mimeType) {
        Set<String> allowedTypes = FileConstant.EXTENSION_MIME_WHITELIST.get(extension);
        if (allowedTypes == null) {
            return false;
        }
        return allowedTypes.contains(mimeType);
    }

    /**
     * 校验 MIME 类型是否在禁用列表中
     *
     * @param mimeType 检测到的 MIME 类型
     * @return true 表示该类型被禁止
     */
    public static boolean isBlockedMimeType(String mimeType) {
        return FileConstant.BLOCKED_MIME_TYPES.contains(mimeType);
    }

    /**
     * 校验提取出的文件名是否安全（防止路径遍历攻击）
     * <p>
     * 规则：
     * 1. 不允许包含路径分隔符（ /  \\ ）
     * 2. 不允许包含 ../
     * 3. 不允许为空
     *
     * @param filename 待校验的文件名（不含路径）
     * @return true 表示文件名安全
     */
    public static boolean isSafeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        if (filename.contains("/") || filename.contains("\\")) {
            return false;
        }
        if (filename.contains("..")) {
            return false;
        }
        return true;
    }

    /**
     * 从原始文件名中提取安全的纯文件名（去除路径部分）
     *
     * @param originalFilename MultipartFile.getOriginalFilename() 的返回值
     * @return 安全的纯文件名；如果输入非法则返回 null
     */
    public static String extractSafeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return null;
        }
        // 提取最后一个路径分隔符之后的部分
        String name = originalFilename.replace('\\', '/');
        int lastSlash = name.lastIndexOf('/');
        if (lastSlash >= 0) {
            name = name.substring(lastSlash + 1);
        }
        if (name.isBlank()) {
            return null;
        }
        return name;
    }
}
