package com.image.upload.imagen.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;

public interface ICloudflareService {
    Map<String, Object> upload(MultipartFile multipartFile) throws Exception;

    Map<String, Object> upload(File file) throws Exception;

    Map<String, Object> update(String publicId, MultipartFile multipartFile) throws Exception;

    void delete(String publicId) throws Exception;
}