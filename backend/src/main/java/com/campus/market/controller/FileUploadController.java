package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/avatar")
    public ApiResponse<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        try {
            String fileUrl = fileStorageService.storeFile(file, "avatars");
            return ApiResponse.success("上传成功", fileUrl);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/post-images")
    public ApiResponse<List<String>> uploadPostImages(@RequestParam("files") MultipartFile[] files) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        try {
            List<String> fileUrls = fileStorageService.storeFiles(files, "posts");
            return ApiResponse.success("上传成功", fileUrls);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/lostfound-images")
    public ApiResponse<List<String>> uploadLostFoundImages(@RequestParam("files") MultipartFile[] files) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        try {
            List<String> fileUrls = fileStorageService.storeFiles(files, "lostfound");
            return ApiResponse.success("上传成功", fileUrls);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
