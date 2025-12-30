package com.image.upload.imagen.service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public interface IS3Service {

    // Metodo para crear un bucket en S3
    String createBucket(String bucketName);

    // Metodo verificar si un bucket existe en S3
    String checkIfBucketExist(String bucketName);

    //Listar los buckets en S3
    List<String> getAllBuckets();

    //Cargar un archivo a un bucket S3
    Boolean uploadFile(String bucketName, String key, Path fileLocation);

    //Descargar un archivo de un bucket S3
    void downloadFile(String bucketName, String key) throws IOException;

    //Generar una URL pre-firmada para un archivo en S3
    String generatePresignedUrl(String bucketName, String key, Duration duration);

    //Generar una URL pre-firmada para subir un archivo a S3
    String generatePresignedUploadUrl(String bucketName, String key, Duration duration);

}
