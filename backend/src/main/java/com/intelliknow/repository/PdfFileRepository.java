package com.intelliknow.repository;

import com.intelliknow.entity.PdfFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PdfFileRepository extends JpaRepository<PdfFile, UUID> {

    // Newest file comes first
    List<PdfFile> findAllByOrderByUploadedAtDesc();
}
