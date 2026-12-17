package com.intelliknow.controller;

import com.intelliknow.entity.PdfFile;
import com.intelliknow.service.PdfService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class PdfController {

    private final PdfService pdfService;

    // Spring gives the PdfService object here
    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    // Gets all uploaded PDFs
    @GetMapping
    public List<PdfFile> getAll() {
        return pdfService.getAll();
    }

    // Uploads a new PDF
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PdfFile upload(@RequestParam("file") MultipartFile file) {
        return pdfService.upload(file);
    }

    // Opens the PDF in the browser
    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> openFile(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfService.getFile(id));
    }

    // Deletes a PDF
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        pdfService.delete(id);
    }
}
