package com.image.upload.imagen.controller;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.exception.BadRequestException;
import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.service.IImagenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/cloudflare/images")
@RequiredArgsConstructor
public class CloudflareImageController {

    private final IImagenService imageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PageResponse<ImageDto>> uploadImage(@RequestParam Long userId, @RequestParam("file") MultipartFile file) {
        try {
            PageResponse<ImageDto> response = imageService.uploadImageCloudflare(userId, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            throw new BadRequestException("Error uploading image: " + e.getMessage());
        }
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<PageResponse<String>> deleteImage(@PathVariable Long id) throws Exception {
        var response = imageService.deleteImageCloudflare(id);
        log.info("Image deleted Cloudflare successfully: {}", response.getMessage());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            PageResponse<ImageDto> response = imageService.updateImageCloudflare(id, file);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            throw new BadRequestException("Error updating image: " + e.getMessage());
        }
    }
}