package com.intelliknow.repository;

import com.intelliknow.entity.PdfFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PdfFileRepository extends JpaRepository<PdfFile, Long> {

    // Newest file comes first
    List<PdfFile> findAllByOrderByIdDesc();
}
