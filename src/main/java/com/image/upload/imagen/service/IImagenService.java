package com.image.upload.imagen.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.entity.Image;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface IImagenService {

    PageResponse<ImageDto> getAllImages(Pageable pageable);

    PageResponse<ImageDto> getImagesByUserId(Long userId, Pageable pageable);

    PageResponse<ImageDto> uploadImageCloudinary(Long userId, MultipartFile file) throws Exception;

    void deleteImage(Image image) throws Exception;

    PageResponse<ImageDto> uploadImageCloudflare(Long userId, MultipartFile file) throws Exception;

    PageResponse<ImageDto> updateImageCloudflare(Long imageId, MultipartFile file) throws Exception;

    PageResponse<ImageDto> updateImageCloudinary(Long imageId, MultipartFile file) throws Exception;

    PageResponse<String> deleteImageCloudflare(Long imageId) throws Exception;

    PageResponse<String> deleteImageCloudinary(Long imageId) throws Exception;

}
