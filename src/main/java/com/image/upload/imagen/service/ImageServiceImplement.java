package com.image.upload.imagen.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.imagen.dto.ImageDto;
import com.image.upload.imagen.entity.Image;
import com.image.upload.imagen.mapper.ImageMapper;
import com.image.upload.imagen.repository.ImageRepository;
import com.image.upload.users.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageServiceImplement implements IImagenService {

    private final ICloudinaryService cloudinaryService;
    private final ICloudflareService cloudflareService;
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;

    @Override
    public PageResponse<ImageDto> getAllImages(Pageable pageable) {
        Page<Image> images = imageRepository.findAll(pageable);
        Page<ImageDto> response = images.map(ImageMapper::toDto);
        if (response.isEmpty()) {
            return PageResponse.empty(
                    response,
                    200,
                    "No se encontraron imagenes"
            );
        }
        return PageResponse.fromPage(
                response,
                200,
                "Imagenes obtenidas exitosamente"
        );
    }

    @Override
    public PageResponse<ImageDto> getImagesByUserId(Long userId, Pageable pageable) {
        Page<Image> images = imageRepository.findAllByUserId(userId, pageable);
        Page<ImageDto> response = images.map(ImageMapper::toDto);
        if (response.isEmpty()) {
            return PageResponse.empty(
                    response,
                    200,
                    "No se encontraron imagenes para el usuario"
            );
        }
        return PageResponse.fromPage(
                response,
                200,
                "Imagenes del usuario obtenidas exitosamente"
        );
    }

    @Override
    @Transactional
    public PageResponse<ImageDto> uploadImageCloudinary(Long userId, MultipartFile file) throws Exception {
        var uploadResult = cloudinaryService.upload(file);
        String url = (String) uploadResult.get("url");
        String publicId = (String) uploadResult.get("public_id");
        var existUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        String code = UUID.randomUUID().toString().substring(0, 4);
        Image image = new Image();
        image.setName(code.concat(Objects.requireNonNull(file.getOriginalFilename())));
        image.setImagenId(publicId);
        image.setImageUrl(url);
        image.setUser(existUser);
        imageRepository.save(image);
        ImageDto imageDto = ImageMapper.toDto(image);
        return PageResponse.single(
                imageDto,
                201,
                "Imagen subida exitosamente Cloudinary"
        );
    }

    @Override
    public void deleteImage(Image image) throws Exception {
        cloudinaryService.delete(image.getImagenId());
        imageRepository.deleteById(image.getId());
    }

    @Override
    public PageResponse<ImageDto> uploadImageCloudflare(Long userId, MultipartFile file) throws Exception {
        Map<String, Object> uploadResult = cloudflareService.upload(file);
        String url = (String) uploadResult.get("url");
        String publicId = (String) uploadResult.get("public_id");

        var existUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        String code = UUID.randomUUID().toString().substring(0, 4);
        Image image = new Image();
        image.setName(code.concat(Objects.requireNonNull(file.getOriginalFilename())));
        image.setImagenId(publicId);
        image.setImageUrl(url);
        image.setUser(existUser);
        imageRepository.save(image);
        ImageDto response = ImageMapper.toDto(image);
        return PageResponse.single(
                response,
                201,
                "Imagen subida exitosamente Cloudflare"
        );
    }

    @Override
    @Transactional
    public PageResponse<ImageDto> updateImageCloudflare(Long imageId, MultipartFile file) throws Exception {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagen no encontrada"));
        cloudflareService.delete(image.getImagenId());
        Map<String, Object> uploadResult = cloudflareService.update(image.getImagenId(), file);
        String url = (String) uploadResult.get("url");
        String publicId = (String) uploadResult.get("public_id");
        image.setName(file.getOriginalFilename());
        image.setImagenId(publicId);
        image.setImageUrl(url);
        imageRepository.save(image);
        ImageDto response = ImageMapper.toDto(image);
        return PageResponse.single(
                response,
                200,
                "Imagen actualizada exitosamente"
        );
    }

    @Override
    @Transactional
    public PageResponse<ImageDto> updateImageCloudinary(Long imageId, MultipartFile file) throws Exception {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagen no encontrada"));
        cloudinaryService.delete(image.getImagenId());
        var uploadResult = cloudinaryService.upload(file);
        String url = (String) uploadResult.get("url");
        String publicId = (String) uploadResult.get("public_id");
        image.setName(file.getOriginalFilename());
        image.setImagenId(publicId);
        image.setImageUrl(url);
        imageRepository.save(image);
        ImageDto response = ImageMapper.toDto(image);
        return PageResponse.single(
                response,
                200,
                "Imagen actualizada exitosamente"
        );
    }

    @Override
    public PageResponse<String> deleteImageCloudflare(Long imageId) throws Exception {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagen no encontrada"));
        cloudflareService.delete(image.getImagenId());
        imageRepository.deleteById(image.getId());
        return PageResponse.single(
                image.getName(),
                200,
                "Imagen eliminada exitosamente"
        );
    }

    @Override
    public PageResponse<String> deleteImageCloudinary(Long imageId) throws Exception {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagen no encontrada"));
        cloudinaryService.delete(image.getImagenId());
        imageRepository.deleteById(image.getId());
        return PageResponse.single(
                image.getName(),
                200,
                "Imagen eliminada exitosamente"
        );
    }
}