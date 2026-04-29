package com.ie.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.ie.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp",
            "pdf", "doc", "docx", "xls", "xlsx",
            "txt", "zip", "rar"
    );
    
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        
        if (!ALLOWED_TYPES.contains(suffix.toLowerCase())) {
            throw new BusinessException("不支持的文件类型：" + suffix);
        }
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String savePath = uploadPath + File.separator + datePath;
        
        File saveDir = new File(savePath);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }
        
        String newFileName = IdUtil.simpleUUID() + "." + suffix;
        String fullPath = savePath + File.separator + newFileName;
        
        try {
            file.transferTo(new File(fullPath));
        } catch (IOException e) {
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
        
        return datePath + "/" + newFileName;
    }
    
    public boolean deleteFile(String filePath) {
        String fullPath = uploadPath + File.separator + filePath;
        return FileUtil.del(fullPath);
    }
}
