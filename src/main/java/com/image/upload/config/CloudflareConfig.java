package com.image.upload.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

@Configuration
public class CloudflareConfig {

    @Value("${cloudflare.endpoint-url}")
    private String endpointUrl;

    @Value("${cloudflare.key-id}")
    private String keyId;

    @Value("${cloudflare.access-secret-key}")
    private String accessSecretKey;

    @Bean("cloudflareS3Client")
    public S3Client cloudflareS3Client() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(keyId, accessSecretKey);

        return S3Client.builder()
                .region(Region.of("auto"))
                .endpointOverride(URI.create(endpointUrl))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }
}