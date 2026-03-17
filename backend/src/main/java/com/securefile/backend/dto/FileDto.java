package com.securefile.backend.dto;

import com.securefile.backend.model.FileEntity;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDto {

    private String id;
    private String originalFilename;
    private String contentType;
    private Long fileSize;
    private FileEntity.ScanStatus scanStatus;
    private String scanResult;
    private LocalDateTime uploadedAt;
    private LocalDateTime scannedAt;

    public static FileDto fromEntity(FileEntity entity) {
        FileDto dto = new FileDto();
        dto.setId(entity.getId());
        dto.setOriginalFilename(entity.getOriginalFilename());
        dto.setContentType(entity.getContentType());
        dto.setFileSize(entity.getFileSize());
        dto.setScanStatus(entity.getScanStatus());
        dto.setScanResult(entity.getScanResult());
        dto.setUploadedAt(entity.getUploadedAt());
        dto.setScannedAt(entity.getScannedAt());
        return dto;
    }
}