package com.atguigu.tingshu.album.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * @author ajin
 * @create 2024-09-29 21:15
 */
public interface FileUploadService {
    /**
     * 文件上传
     * @return
     */
    String uploadImage(MultipartFile file);

    String upload(MultipartFile file);
}
