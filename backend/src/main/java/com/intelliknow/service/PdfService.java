package com.intelliknow.service;

import com.intelliknow.entity.PdfFile;
import com.intelliknow.repository.PdfFileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    private final PdfFileRepository pdfFileRepository;
    private final VectorStore vectorStore;
    private final String uploadFolder;

    // Takes the repository, vector store and upload folder name from Spring
    public PdfService(PdfFileRepository pdfFileRepository, VectorStore vectorStore,
                      @Value("${app.upload-folder}") String uploadFolder) {
        this.pdfFileRepository = pdfFileRepository;
        this.vectorStore = vectorStore;
        this.uploadFolder = uploadFolder;
    }

    // Gets the list of uploaded PDFs
    public List<PdfFile> getAll() {
        return pdfFileRepository.findAllByOrderByUploadedAtDesc();
    }

    // Reads the PDF, saves its text in the vector database and keeps the file
    // If any step fails, @Transactional removes the database changes
    @Transactional
    public PdfFile upload(MultipartFile file) {
        checkFileName(file.getOriginalFilename());

        List<Document> pages = readPages(file);
        PdfFile pdfFile = saveDetails(file, pages.size());
        saveText(pages, pdfFile);
        saveFile(file, pdfFile.getId());

        log.info("Uploaded {} with {} pages", pdfFile.getName(), pdfFile.getPages());
        return pdfFile;
    }

    // Gets the original PDF so that the user can open it
    public Resource getFile(UUID id) {
        findById(id);
        return new FileSystemResource(getPath(id));
    }

    // Deletes the PDF from the database, the vector store and the folder
    @Transactional
    public void delete(UUID id) {
        PdfFile pdfFile = findById(id);
        vectorStore.delete("documentId == '" + id + "'");
        pdfFileRepository.delete(pdfFile);

        try {
            Files.deleteIfExists(getPath(id));
        } catch (IOException e) {
            log.error("Could not delete file {}", id, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not delete the file.");
        }
    }

    // Allows only .pdf files
    private void checkFileName(String fileName) {
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed.");
        }
    }

    // Saves the name, size and page count in the database
    private PdfFile saveDetails(MultipartFile file, int pages) {
        PdfFile pdfFile = new PdfFile();
        pdfFile.setName(file.getOriginalFilename());
        pdfFile.setSize(file.getSize());
        pdfFile.setPages(pages);
        return pdfFileRepository.save(pdfFile);
    }

    // Gets the text of each page
    private List<Document> readPages(MultipartFile file) {
        List<Document> pages;
        try {
            pages = new PagePdfDocumentReader(file.getResource()).read();
        } catch (Exception e) {
            log.error("Could not read PDF", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read this PDF.");
        }

        if (pages.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No text found in this PDF. Scanned PDFs are not supported.");
        }
        return pages;
    }

    // Splits the text into small parts and saves them with their embeddings
    private void saveText(List<Document> pages, PdfFile pdfFile) {
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(500).build();
        List<Document> parts = splitter.split(pages);

        for (Document part : parts) {
            part.getMetadata().put("documentId", pdfFile.getId().toString());
            part.getMetadata().put("fileName", pdfFile.getName());
        }

        try {
            vectorStore.add(parts);
        } catch (Exception e) {
            log.error("Could not create embeddings", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not process the PDF. Check that Ollama is running and nomic-embed-text is downloaded.");
        }
    }

    // Saves the PDF in the uploads folder, with the id as the file name
    private void saveFile(MultipartFile file, UUID id) {
        try {
            Files.createDirectories(Path.of(uploadFolder));
            Files.write(getPath(id), file.getBytes());
        } catch (IOException e) {
            log.error("Could not save file", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the file.");
        }
    }

    // Finds a PDF or sends a 404 error
    private PdfFile findById(UUID id) {
        return pdfFileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found."));
    }

    // Gives the location of a saved PDF
    private Path getPath(UUID id) {
        return Path.of(uploadFolder, id + ".pdf");
    }
}
