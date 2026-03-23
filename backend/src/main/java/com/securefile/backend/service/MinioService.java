package com.securefile.backend.service;

import com.securefile.backend.config.MinioProperties;
import io.minio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public void uploadFile(String filename, MultipartFile file) throws Exception {
        createBucketIfNotExists();
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(properties.bucketName())
                        .object(filename)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );
        log.info("Fichier uploadé dans MinIO : {}", filename);
    }

    public InputStream downloadFile(String filename) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(properties.bucketName())
                        .object(filename)
                        .build()
        );
    }

    public void deleteFile(String filename) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(properties.bucketName())
                        .object(filename)
                        .build()
        );
        log.info("Fichier supprimé de MinIO : {}", filename);
    }

    private void createBucketIfNotExists() throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                        .bucket(properties.bucketName())
                        .build()
        );
        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(properties.bucketName())
                            .build()
            );
            log.info("Bucket créé : {}", properties.bucketName());
        }
    }
}