package com.securefile.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "minio")
public record MinioProperties(
        String url,
        String accessKey,
        String secretKey,
        String bucketName,
        int connectTimeout,
        int writeTimeout,
        int readTimeout
) {}