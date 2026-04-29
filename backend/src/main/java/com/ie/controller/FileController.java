package com.ie.controller;

import com.ie.common.Result;
import com.ie.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件管理", description = "文件上传、下载等接口")
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {
    
    private final FileService fileService;
    
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String filePath = fileService.uploadFile(file);
        return Result.success("上传成功", filePath);
    }
    
    @Operation(summary = "删除文件")
    @DeleteMapping("/delete")
    public Result<Boolean> delete(@RequestParam String filePath) {
        return Result.success(fileService.deleteFile(filePath));
    }
}
