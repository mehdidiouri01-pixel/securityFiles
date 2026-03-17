package com.securefile.backend.repository;

import com.securefile.backend.model.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, String> {

    List<FileEntity> findByScanStatus(FileEntity.ScanStatus scanStatus);

    List<FileEntity> findAllByOrderByUploadedAtDesc();
}