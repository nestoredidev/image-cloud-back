package com.image.upload.imagen.controller;


import com.image.upload.common.pagination.PageResponse;
import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.service.ImageServiceImplement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/image")
@RequiredArgsConstructor
@Slf4j
public class CloudinaryController {
    private final ImageServiceImplement imageService;

    @PostMapping("/upload")
    public ResponseEntity<PageResponse<ImageDto>> uploadImage(@RequestParam Long userId, @RequestPart MultipartFile file) throws Exception {
        var response = imageService.uploadImageCloudinary(userId, file);
        log.info("Image uploaded Cloudinary successfully: {}", response.getMessage());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/update/{imageId}")
    public ResponseEntity<PageResponse<ImageDto>> updateImage(
            @PathVariable Long imageId,
            @RequestPart MultipartFile file) throws Exception {
        var response = imageService.updateImageCloudinary(imageId, file);
        log.info("Image updated Cloudinary successfully: {}", response.getMessage());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/delete/{imageId}")
    public ResponseEntity<PageResponse<String>> deleteImage(@PathVariable Long imageId) throws Exception {
        var response = imageService.deleteImageCloudinary(imageId);
        log.info("Image deleted Cloudinary successfully: {}", response.getMessage());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
