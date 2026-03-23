package com.securefile.backend.dto;

import com.securefile.backend.model.FileEntity;
import java.time.LocalDateTime;

public record FileDto(
        String id,
        String originalFilename,
        String contentType,
        Long fileSize,
        FileEntity.ScanStatus scanStatus,
        String scanResult,
        LocalDateTime uploadedAt,
        LocalDateTime scannedAt
) {
    public static FileDto fromEntity(FileEntity entity) {
        return new FileDto(
                entity.getId(),
                entity.getOriginalFilename(),
                entity.getContentType(),
                entity.getFileSize(),
                entity.getScanStatus(),
                entity.getScanResult(),
                entity.getUploadedAt(),
                entity.getScannedAt()
        );
    }
}