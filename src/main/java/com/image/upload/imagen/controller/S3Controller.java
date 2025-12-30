package com.image.upload.imagen.controller;

import com.image.upload.imagen.service.IS3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/s3")
@RequiredArgsConstructor
public class S3Controller {


    @Value("${spring.destination.folder}")
    private String destinationFolder;

    private final IS3Service s3Service;

    @PostMapping("/create-bucket")
    public ResponseEntity<String> createBucket(@RequestParam String bucketName) {
        String response = this.s3Service.createBucket(bucketName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-bucket")

    public ResponseEntity<String> checkIfBucketExist(@RequestParam String bucketName) {
        String response = this.s3Service.checkIfBucketExist(bucketName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all-buckets")
    public ResponseEntity<List<String>> getAllBuckets() {
        List<String> response = this.s3Service.getAllBuckets();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload-file")
    public ResponseEntity<String> uploadFile(@RequestParam String bucketName,
                                             @RequestParam String key,
                                             @RequestPart MultipartFile file) throws IOException {
        try {
            Path staticPath = Paths.get(destinationFolder);
            if (!Files.exists(staticPath)) {
                Files.createDirectories(staticPath);
            }
            Path filePath = staticPath.resolve(file.getOriginalFilename());
            Path finalPath = Files.write(filePath, file.getBytes());
            Boolean response = this.s3Service.uploadFile(bucketName, key, finalPath);
            if (response) {
                Files.delete(finalPath);
                return ResponseEntity.ok("El archivo se subio correctamente al bucket: " + bucketName);
            } else {
                return ResponseEntity.status(500).body("Error al subir el archivo al bucket: " + bucketName);
            }
        } catch (IOException exception) {
            throw new IOException("Error al subir el archivo", exception);
        }

    }

    @PostMapping("/download-file")
    public ResponseEntity<String> downloadFile(@RequestParam String bucketName,
                                               @RequestParam String key) throws IOException {
        try {
            this.s3Service.downloadFile(bucketName, key);
            return ResponseEntity.ok("El archivo se descargo correctamente del bucket: " + bucketName);
        } catch (IOException exception) {
            throw new IOException("Error al descargar el archivo", exception);
        }
    }

    @PostMapping("/upload-presigned-url")
    public ResponseEntity<String> generatePresignedUploadUrl(@RequestParam String BucketName, @RequestParam String key, @RequestParam Long duration) {
        Duration durationToLive = Duration.ofMinutes(duration);
        String response = this.s3Service.generatePresignedUploadUrl(BucketName, key, durationToLive);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/downland-presigned-url")
    public ResponseEntity<String> generatePresignedUrl(@RequestParam String BucketName, @RequestParam String key, @RequestParam Long duration) {
        Duration durationToLive = Duration.ofMinutes(duration);
        String response = this.s3Service.generatePresignedUrl(BucketName, key, durationToLive);
        return ResponseEntity.ok(response);
    }

}
