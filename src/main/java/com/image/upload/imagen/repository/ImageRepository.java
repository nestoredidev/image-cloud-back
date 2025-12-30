package com.image.upload.imagen.repository;

import com.image.upload.imagen.entity.Image;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
    boolean existsByImagenId(String imagenId);

    Page<Image> findAllByUserId(Long userId, Pageable pageable);
}
