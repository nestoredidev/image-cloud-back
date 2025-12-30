package com.image.upload.imagen.mapper;

import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.entity.Image;

public class ImageMapper {
    public static ImageDto toDto(Image image) {
        if (image == null) {
            return null;
        }
        ImageDto dto = new ImageDto();
        dto.setId(image.getId());
        dto.setName(image.getName());
        dto.setImagenId(image.getImagenId());
        dto.setImageUrl(image.getImageUrl());
        dto.setAuthor(image.getUser().getUsername());
        return dto;
    }
}
