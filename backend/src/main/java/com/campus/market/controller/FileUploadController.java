package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    private boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    @PostMapping("/avatar")
    public ApiResponse<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (!isAuthenticated()) {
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
    public ApiResponse<List<String>> uploadPostImages(HttpServletRequest request) {
        if (!isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        try {
            List<MultipartFile> files = extractFiles(request);
            if (files.isEmpty()) {
                return ApiResponse.error("没有上传的文件");
            }
            List<String> fileUrls = fileStorageService.storeFiles(files.toArray(new MultipartFile[0]), "posts");
            return ApiResponse.success("上传成功", fileUrls);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/lostfound-images")
    public ApiResponse<List<String>> uploadLostFoundImages(HttpServletRequest request) {
        if (!isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        try {
            List<MultipartFile> files = extractFiles(request);
            if (files.isEmpty()) {
                return ApiResponse.error("没有上传的文件");
            }
            List<String> fileUrls = fileStorageService.storeFiles(files.toArray(new MultipartFile[0]), "lostfound");
            return ApiResponse.success("上传成功", fileUrls);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    private List<MultipartFile> extractFiles(HttpServletRequest request) {
        List<MultipartFile> files = new ArrayList<>();
        if (request instanceof MultipartHttpServletRequest) {
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            
            for (Map.Entry<String, List<MultipartFile>> entry : multipartRequest.getMultiFileMap().entrySet()) {
                files.addAll(entry.getValue());
            }
        }
        return files;
    }
}
