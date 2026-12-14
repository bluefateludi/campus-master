package com.copyctrl.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.constant.SystemConstants;
import com.copyctrl.campus.common.model.ApiResponse;
import com.copyctrl.storage.FileStorage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

@Slf4j
@RestController
public class FileUploadController {

    @Autowired
    private FileStorage fileStorage;

    @PostMapping("/pic")
    public ApiResponse uploadImage(@RequestParam("file") MultipartFile image) {
        return save(SystemConstants.PICTURE_DIR, image);
    }

    @DeleteMapping("/pic")
    public ApiResponse deleteBlogImg(@RequestBody String filename) {
        return delete(SystemConstants.PICTURE_DIR, filename);
    }

    @PostMapping("/dynamic")
    public ApiResponse uploadDynamicImage(@RequestParam("file") MultipartFile image) {
        return save(SystemConstants.DYNAMIC_DIR, image);
    }

    @DeleteMapping("/dynamic")
    public ApiResponse deleteDynamicImg(@RequestBody String filename) {
        return delete(SystemConstants.DYNAMIC_DIR, filename);
    }

    @GetMapping("/media/{kind}/{fileName:.+}")
    public ResponseEntity<Resource> read(@PathVariable String kind, @PathVariable String fileName) throws IOException {
        File file = fileStorage.resolve(kind, fileName);
        if (!file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .contentType(MediaType.parseMediaType(FileStorage.contentType(fileName)))
                .body(new FileSystemResource(file));
    }

    private ApiResponse save(String kind, MultipartFile image) {
        try {
            String fileName = fileStorage.save(kind, image);
            log.debug("文件上传成功，{}", fileName);
            return ApiResponse.ofSuccess(fileName);
        } catch (IOException e) {
            log.error("文件上传失败:" + e.getMessage());
            return ApiResponse.ofFailure(e.getMessage());
        }
    }

    private ApiResponse delete(String kind, String filename) {
        try {
            Map map = JSONUtil.toBean(filename, Map.class);
            Object name = map.get("fileName");
            if (name == null) {
                return ApiResponse.ofFailure("错误的文件名称");
            }
            File file = fileStorage.resolve(kind, name.toString());
            if (file.isDirectory() || !file.isFile()) {
                return ApiResponse.ofFailure("错误的文件名称");
            }
            FileUtil.del(file);
            return ApiResponse.ofSuccess(null);
        } catch (IOException e) {
            return ApiResponse.ofFailure(e.getMessage());
        }
    }
}
