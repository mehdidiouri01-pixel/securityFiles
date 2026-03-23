package com.securefile.backend.service;

import com.securefile.backend.model.FileEntity;
import com.securefile.backend.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScanService {

    private final FileRepository fileRepository;
    private final MinioService minioService;
    private final ClamAVService clamAVService;

    @Async("taskExecutor")
    public void scanFileAsync(FileEntity entity) {
        try {
            entity.setScanStatus(FileEntity.ScanStatus.SCANNING);
            fileRepository.save(entity);

            InputStream inputStream = minioService.downloadFile(entity.getStoredFilename());
            String result = clamAVService.scanFile(inputStream);

            entity.setScannedAt(LocalDateTime.now());
            entity.setScanResult(result);

            if (clamAVService.isClean(result)) {
                entity.setScanStatus(FileEntity.ScanStatus.CLEAN);
                log.info("Fichier CLEAN : {}", entity.getOriginalFilename());
            } else if (clamAVService.isInfected(result)) {
                entity.setScanStatus(FileEntity.ScanStatus.INFECTED);
                minioService.deleteFile(entity.getStoredFilename());
                log.warn("Fichier INFECTÉ supprimé : {}", entity.getOriginalFilename());
            } else {
                entity.setScanStatus(FileEntity.ScanStatus.ERROR);
                log.error("Erreur scan : {}", entity.getOriginalFilename());
            }

            fileRepository.save(entity);

        } catch (Exception e) {
            log.error("Erreur lors du scan : {}", e.getMessage());
            entity.setScanStatus(FileEntity.ScanStatus.ERROR);
            fileRepository.save(entity);
        }
    }
}