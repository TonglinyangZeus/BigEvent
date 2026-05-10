package com.Cuz.controller;

import cn.xuyanwu.spring.file.storage.FileInfo;
import cn.xuyanwu.spring.file.storage.FileStorageService;
import com.Cuz.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/upload")
public class FileUploadController {
    
    @Autowired
    private FileStorageService fileStorageService;
    
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        // 校验文件是否正确
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        // 限制文件类型
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !ALLOWED_TYPES.contains(contentType)) {
            return Result.error("只支持上传图片文件（JPG、PNG、GIF、WebP）");
        }
        
        try {
            FileInfo fileInfo = fileStorageService.of(file)
                    .setPath("article-images/")
                    .upload();
            
            if (fileInfo == null) {
                return Result.error("文件上传失败");
            }
            
            return Result.success(fileInfo.getUrl());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传异常：" + e.getMessage());
        }
    }
}
