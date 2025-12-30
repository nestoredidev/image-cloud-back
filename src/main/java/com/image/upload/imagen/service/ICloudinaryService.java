package com.image.upload.imagen.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;

public interface ICloudinaryService {

    Map<?, ?> upload(MultipartFile multipartFile) throws Exception;

    Map<?, ?> upload(File multipartFile) throws Exception;

    Map<?, ?> upload(String imageId, MultipartFile multipartFile) throws Exception;

    Map<?, ?> delete(String id) throws Exception;

}
