package com.hospital.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 上传头像
     */
    String uploadAvatar(MultipartFile file);

    /**
     * 上传图片
     */
    String uploadImage(MultipartFile file);
}
