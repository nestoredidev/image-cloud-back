package com.image.upload.imagen.service;

import com.image.upload.common.File.FileConvert;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
/*@RequiredArgsConstructor*/
public class CloudflareServiceImplement implements ICloudflareService {

    private final S3Client cloudflareS3Client;

    @Value("${cloudflare.bucket-name}")
    private String bucketName;

    @Value("${cloudflare.public-url}")
    private String publicUrl;

    public CloudflareServiceImplement(@Qualifier("cloudflareS3Client") S3Client cloudflareS3Client) {
        this.cloudflareS3Client = cloudflareS3Client;
    }

    @Override
    public Map<String, Object> upload(MultipartFile multipartFile) throws Exception {
        File file = FileConvert.fileConvert(multipartFile);
        try {
            return upload(file);
        } finally {
            if (file.exists()) {
                file.delete();
            }
        }
    }

    @Override
    public Map<String, Object> upload(File file) throws Exception {
        String fileName = UUID.randomUUID().toString() + "_" + file.getName();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType(getContentType(fileName))
                .build();

        cloudflareS3Client.putObject(putObjectRequest, RequestBody.fromFile(file));

        String url = publicUrl + "/" + fileName;

        Map<String, Object> result = new HashMap<>();
        result.put("url", url);
        result.put("public_id", fileName);
        return result;
    }

    @Override
    public Map<String, Object> update(String publicId, MultipartFile multipartFile) throws Exception {
        delete(publicId);
        return upload(multipartFile);
    }

    @Override
    public void delete(String publicId) throws Exception {
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(publicId)
                .build();

        cloudflareS3Client.deleteObject(deleteObjectRequest);
    }

    /*private File convertFile(MultipartFile multipartFile) throws IOException {
        File file = new File(System.getProperty("java.io.tmpdir") + "/" +
                Objects.requireNonNull(multipartFile.getOriginalFilename()));
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(multipartFile.getBytes());
        }
        return file;
    }*/

    private String getContentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }
}