package com.securefile.backend.service;

import com.securefile.backend.dto.FileDto;
import com.securefile.backend.model.FileEntity;
import com.securefile.backend.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {

    private final FileRepository fileRepository;
    private final MinioService minioService;
    private final ClamAVService clamAVService;

    public FileDto uploadFile(MultipartFile file) throws Exception {
        // 1. Générer un nom unique pour le stockage
        String storedFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // 2. Uploader dans MinIO
        minioService.uploadFile(storedFilename, file);

        // 3. Sauvegarder les métadonnées en BDD avec statut PENDING
        FileEntity entity = new FileEntity();
        entity.setOriginalFilename(file.getOriginalFilename());
        entity.setStoredFilename(storedFilename);
        entity.setContentType(file.getContentType());
        entity.setFileSize(file.getSize());
        entity.setScanStatus(FileEntity.ScanStatus.PENDING);
        entity.setUploadedAt(LocalDateTime.now());
        fileRepository.save(entity);

        // 4. Lancer le scan en arrière-plan
        scanFileAsync(entity);

        return FileDto.fromEntity(entity);
    }

    @Async
    public void scanFileAsync(FileEntity entity) {
        try {
            // Passer en statut SCANNING
            entity.setScanStatus(FileEntity.ScanStatus.SCANNING);
            fileRepository.save(entity);

            // Récupérer le fichier depuis MinIO
            InputStream inputStream = minioService.downloadFile(entity.getStoredFilename());

            // Scanner avec ClamAV
            String result = clamAVService.scanFile(inputStream);
            entity.setScannedAt(LocalDateTime.now());
            entity.setScanResult(result);

            // Mettre à jour le statut selon le résultat
            if (clamAVService.isClean(result)) {
                entity.setScanStatus(FileEntity.ScanStatus.CLEAN);
                log.info("Fichier CLEAN : {}", entity.getOriginalFilename());
            } else if (clamAVService.isInfected(result)) {
                entity.setScanStatus(FileEntity.ScanStatus.INFECTED);
                // Supprimer le fichier infecté de MinIO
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

    public InputStream downloadFile(String id) throws Exception {
        FileEntity entity = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fichier non trouvé"));

        if (entity.getScanStatus() != FileEntity.ScanStatus.CLEAN) {
            throw new RuntimeException("Fichier non disponible - statut : " + entity.getScanStatus());
        }

        return minioService.downloadFile(entity.getStoredFilename());
    }

    public List<FileDto> getAllFiles() {
        return fileRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(FileDto::fromEntity)
                .collect(Collectors.toList());
    }

    public FileDto getFileById(String id) {
        FileEntity entity = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fichier non trouvé"));
        return FileDto.fromEntity(entity);
    }
}