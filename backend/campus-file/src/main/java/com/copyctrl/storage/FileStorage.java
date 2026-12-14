package com.copyctrl.storage;

import com.copyctrl.campus.common.constant.SystemConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class FileStorage {

    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "bmp"));

    @Value("${campus.file.root:./data/upload}")
    private String root;

    @PostConstruct
    public void init() {
        directory(SystemConstants.PICTURE_DIR);
        directory(SystemConstants.DYNAMIC_DIR);
    }

    public String save(String kind, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("空文件");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IOException("文件超过 10MB");
        }
        String suffix = suffix(file.getOriginalFilename());
        if (!TYPES.contains(suffix)) {
            throw new IOException("只允许上传图片");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;
        File dest = new File(directory(kind), fileName);
        file.transferTo(dest);
        return fileName;
    }

    public File resolve(String kind, String fileName) throws IOException {
        if (fileName == null || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            throw new IOException("错误的文件名称");
        }
        File dir = directory(kind).getCanonicalFile();
        File target = new File(dir, fileName).getCanonicalFile();
        if (!target.getPath().startsWith(dir.getPath() + File.separator)) {
            throw new IOException("错误的文件名称");
        }
        return target;
    }

    public File directory(String kind) {
        if (!SystemConstants.PICTURE_DIR.equals(kind) && !SystemConstants.DYNAMIC_DIR.equals(kind)) {
            throw new IllegalArgumentException("错误的图片类别");
        }
        File dir = new File(root, kind);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("无法创建图片目录 " + dir.getAbsolutePath());
        }
        return dir;
    }

    public static String contentType(String fileName) {
        String suffix = suffix(fileName);
        if ("png".equals(suffix)) {
            return "image/png";
        }
        if ("gif".equals(suffix)) {
            return "image/gif";
        }
        if ("webp".equals(suffix)) {
            return "image/webp";
        }
        if ("bmp".equals(suffix)) {
            return "image/bmp";
        }
        return "image/jpeg";
    }

    private static String suffix(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
