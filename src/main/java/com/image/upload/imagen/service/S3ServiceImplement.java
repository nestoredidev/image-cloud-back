package com.image.upload.imagen.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

@Service
/*@RequiredArgsConstructor*/
public class S3ServiceImplement implements IS3Service {

    @Value("${spring.destination.folder}")
    private String destinationFolder;

    private final S3Client s3Client;

    private final S3Presigner s3Presigner;

    public S3ServiceImplement(@Qualifier("awsS3Client") S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    @Override
    public String createBucket(String bucketName) {
        CreateBucketResponse bucket = this.s3Client.createBucket(builder -> builder.bucket(bucketName));
        return "El bucket fue creado en la ubicacion" + bucket.location();
    }

    @Override
    public String checkIfBucketExist(String bucketName) {
        try {
            this.s3Client.headBucket((builder) -> builder.bucket(bucketName));
            return "El bucket existe con nombre: " + bucketName;
        } catch (S3Exception e) {
            return "El bucket no existe con nombre: " + bucketName;
        }
    }

    @Override
    public List<String> getAllBuckets() {
        ListBucketsResponse response = this.s3Client.listBuckets();
        if (response.hasBuckets()) {
            return response.buckets().stream().map(Bucket::name).toList();
        } else {
            return List.of();
        }
    }

    @Override
    public Boolean uploadFile(String bucketName, String key, Path fileLocation) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        PutObjectResponse response = this.s3Client.putObject(putObjectRequest, fileLocation);
        return response.sdkHttpResponse().isSuccessful();
    }

    @Override
    public void downloadFile(String bucketName, String key) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        ResponseBytes<GetObjectResponse> response = this.s3Client.getObjectAsBytes(getObjectRequest);
        String filename;
        if (key.contains("/")) {
            filename = key.substring(key.lastIndexOf("/"));
        } else {
            filename = key;
        }
        String filePath = Paths.get(destinationFolder, filename).toString();
        File file = new File(filePath);
        file.getParentFile().mkdir();
        try (FileOutputStream fileInputStream = new FileOutputStream(file)) {
            fileInputStream.write(response.asByteArray());
        } catch (IOException e) {
            throw new IOException("Error al descargar el archivo: " + e.getCause());
        }


    }

    @Override
    public String generatePresignedUploadUrl(String bucketName, String key, Duration duration) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(duration)
                .putObjectRequest(putObjectRequest)
                .build();
        PresignedPutObjectRequest response = this.s3Presigner.presignPutObject(presignRequest);
        URL url = response.url();
        return url.toString();
    }

    @Override
    public String generatePresignedUrl(String bucketName, String key, Duration duration) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(duration)
                .getObjectRequest(getObjectRequest)
                .build();
        PresignedGetObjectRequest response = this.s3Presigner.presignGetObject(presignRequest);
        URL url = response.url();
        return url.toString();
    }
}
