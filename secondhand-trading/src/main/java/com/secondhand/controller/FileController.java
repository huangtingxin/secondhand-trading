package com.secondhand.controller;

import com.secondhand.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value("${file.upload-path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        log.info("开始上传文件, 文件名: {}, 大小: {}", file.getOriginalFilename(), file.getSize());
        
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        try {
            // 确保路径以/结尾
            if (!uploadPath.endsWith("/")) {
                uploadPath = uploadPath + "/";
            }
            
            // 创建上传目录
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                log.info("创建上传目录: {}", uploadPath);
                boolean created = dir.mkdirs();
                if (!created) {
                    log.error("创建上传目录失败: {}", uploadPath);
                    return Result.error("创建上传目录失败");
                }
            }

            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            File dest = new File(uploadPath + filename);
            log.info("保存文件到: {}", dest.getAbsolutePath());
            file.transferTo(dest);

            // 验证文件是否成功保存
            if (!dest.exists()) {
                log.error("文件保存失败，文件不存在: {}", dest.getAbsolutePath());
                return Result.error("文件保存失败");
            }

            // 返回文件访问URL
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/" + filename);
            result.put("filename", filename);
            
            log.info("文件上传成功: {}", filename);
            return Result.success(result);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传异常", e);
            return Result.error("文件上传异常: " + e.getMessage());
        }
    }
}
