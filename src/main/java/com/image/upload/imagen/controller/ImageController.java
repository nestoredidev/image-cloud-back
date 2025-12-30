package com.image.upload.imagen.controller;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.common.pagination.Pagination;
import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.service.IImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {

    private final IImagenService imageService;

    @GetMapping
    public ResponseEntity<PageResponse<ImageDto>> getAllImages(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sort,
            @RequestParam(value = "direction", defaultValue = "desc") String direction
    ) {
        Pageable pageable = Pagination.createPageable(page, size, sort, direction);
        PageResponse<ImageDto> response = imageService.getAllImages(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/user")
    public ResponseEntity<PageResponse<ImageDto>> getImagesByUserId(
            @RequestParam Long userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sort,
            @RequestParam(value = "direction", defaultValue = "desc") String direction) {
        Pageable pageable = Pagination.createPageable(page, size, sort, direction);
        PageResponse<ImageDto> response = imageService.getImagesByUserId(userId, pageable);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
