package com.catcare.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 本地文件上传：保存到 file.upload-dir，返回可通过 /uploads/** 访问的 URL 路径
 */
@Component
public class FileUploadUtil {

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    /**
     * 保存图片文件到 uploads/posts/ 下，返回如 /uploads/posts/xxx.jpg
     * 仅接受图片后缀，否则返回 null
     */
    public String savePostImage(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isEmpty()) return null;
        String ext = null;
        int i = originalName.lastIndexOf('.');
        if (i >= 0 && i < originalName.length() - 1) {
            ext = originalName.substring(i + 1).toLowerCase();
        }
        if (ext == null || !ALLOWED_EXTENSIONS.contains(ext)) return null;
        try {
            Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path postsDir = base.resolve("posts");
            Files.createDirectories(postsDir);
            String filename = UUID.randomUUID().toString() + "." + ext;
            Path target = postsDir.resolve(filename);
            file.transferTo(target.toFile());
            return "/uploads/posts/" + filename;
        } catch (Exception e) {
            return null;
        }
    }
}
