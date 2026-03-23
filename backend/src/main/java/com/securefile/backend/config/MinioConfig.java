package com.securefile.backend.config;

import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class MinioConfig {

    private final MinioProperties properties;

    @Bean
    public MinioClient minioClient() {
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .connectTimeout(properties.connectTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(properties.writeTimeout(), TimeUnit.MILLISECONDS)
                .readTimeout(properties.readTimeout(), TimeUnit.MILLISECONDS)
                .build();

        return MinioClient.builder()
                .endpoint(properties.url())
                .credentials(properties.accessKey(), properties.secretKey())
                .httpClient(httpClient)
                .build();
    }
}