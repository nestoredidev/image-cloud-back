package com.image.upload.imagen.service;

import com.cloudinary.utils.ObjectUtils;
import com.image.upload.common.File.FileConvert;
import com.image.upload.config.CloudinaryConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImplement implements ICloudinaryService {
    private final CloudinaryConfig cloudinary;

    @Override
    public Map<?, ?> upload(MultipartFile multipartFile) throws Exception {
        File file = FileConvert.fileConvert(multipartFile);
        Map result = cloudinary.cloudinary().uploader().upload(file, ObjectUtils.emptyMap());
        Files.deleteIfExists(file.toPath());
        String url = (String) result.get("secure_url");
        String publicId = (String) result.get("public_id");
        return Map.of(
                "url", url,
                "public_id", publicId
        );
    }

    @Override
    public Map<?, ?> upload(File file) throws Exception {
        Map result = cloudinary.cloudinary().uploader().upload(file, ObjectUtils.emptyMap());
        Files.deleteIfExists(file.toPath());
        String url = (String) result.get("secure_url");
        String publicId = (String) result.get("public_id");
        return Map.of(
                "url", url,
                "public_id", publicId
        );
    }

    @Override
    public Map<?, ?> upload(String imageId, MultipartFile multipartFile) throws Exception {
        delete(imageId);
        return upload(multipartFile);
    }

    @Override
    public Map<?, ?> delete(String id) throws Exception {
        Map<?, ?> res = cloudinary.cloudinary().uploader().destroy(id, ObjectUtils.emptyMap());
        return res;
    }
}
