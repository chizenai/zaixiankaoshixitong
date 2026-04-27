package com.exam.controller;

import com.exam.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {
    
    @Value("${file.upload-path:uploads}")
    private String uploadPath;
    
    @Value("${file.max-size:10485760}")
    private Long maxSize;
    
    private static final List<String> ALLOWED_IMAGE_TYPES = List.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = List.of(".jpg", ".jpeg", ".png", ".gif", ".webp");
    
    @PostMapping("/image")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error(400, "请选择要上传的文件");
        }
        
        if (file.getSize() > maxSize) {
            return Result.error(400, "文件大小不能超过" + (maxSize / 1024 / 1024) + "MB");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error(400, "文件名不能为空");
        }
        
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            return Result.error(400, "不支持的文件格式，仅支持：" + String.join(", ", ALLOWED_IMAGE_EXTENSIONS));
        }
        
        try {
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String uploadDir = uploadPath + File.separator + "images" + File.separator + datePath;
            
            Path dirPath = Paths.get(uploadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
            Path filePath = dirPath.resolve(newFilename);
            
            Files.copy(file.getInputStream(), filePath);
            
            String accessUrl = "/api/uploads/images/" + datePath + "/" + newFilename;
            
            log.info("图片上传成功: {}", accessUrl);
            return Result.success(accessUrl, "上传成功");
            
        } catch (IOException e) {
            log.error("图片上传失败", e);
            return Result.error(500, "上传失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/images")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<List<String>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.error(400, "请选择要上传的文件");
        }
        
        List<String> urls = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            try {
                Result<String> result = uploadImage(file);
                if (result.getCode() == 200) {
                    urls.add(result.getData());
                } else {
                    errors.add("第" + (i + 1) + "个文件: " + result.getMessage());
                }
            } catch (Exception e) {
                errors.add("第" + (i + 1) + "个文件上传失败: " + e.getMessage());
            }
        }
        
        if (!errors.isEmpty() && urls.isEmpty()) {
            return Result.error(500, "所有文件上传失败：" + String.join("; ", errors));
        }
        
        return Result.success(urls, errors.isEmpty() ? "全部上传成功" : "部分上传成功");
    }
}
