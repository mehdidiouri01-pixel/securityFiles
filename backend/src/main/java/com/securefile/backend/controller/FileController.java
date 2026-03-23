package com.securefile.backend.controller;

import com.securefile.backend.dto.FileDto;
import com.securefile.backend.model.FileEntity;
import com.securefile.backend.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileDto> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            FileDto dto = fileService.uploadFile(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (Exception e) {
            log.error("Erreur upload : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<FileDto>> getAllFiles() {
        return ResponseEntity.ok(fileService.getAllFiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileDto> getFileById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(fileService.getFileById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadFile(@PathVariable String id) {
        try {
            FileDto dto = fileService.getFileById(id);

            // Fichier en attente ou en cours de scan
            if (dto.scanStatus() == FileEntity.ScanStatus.PENDING ||
                    dto.scanStatus() == FileEntity.ScanStatus.SCANNING) {
                return ResponseEntity
                        .status(HttpStatus.ACCEPTED)
                        .body("Fichier en cours d'analyse, veuillez réessayer dans quelques instants.");
            }

            // Fichier infecté
            if (dto.scanStatus() == FileEntity.ScanStatus.INFECTED) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("Fichier rejeté — virus détecté.");
            }

            // Erreur de scan
            if (dto.scanStatus() == FileEntity.ScanStatus.ERROR) {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erreur lors de l'analyse du fichier.");
            }

            // Fichier CLEAN — téléchargement autorisé
            InputStream inputStream = fileService.downloadFile(id);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + dto.originalFilename() + "\"")
                    .contentType(MediaType.parseMediaType(dto.contentType()))
                    .body(new InputStreamResource(inputStream));

        } catch (Exception e) {
            log.error("Erreur download : {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}