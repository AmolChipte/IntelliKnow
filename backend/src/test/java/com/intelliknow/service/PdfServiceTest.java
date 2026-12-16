package com.intelliknow.service;

import com.intelliknow.repository.PdfFileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PdfServiceTest {

    private final PdfFileRepository pdfFileRepository = mock(PdfFileRepository.class);
    private final PdfService pdfService = new PdfService(pdfFileRepository, mock(VectorStore.class), "target/uploads");

    // A png file should give an error
    @Test
    void doesNotAcceptOtherFileTypes() {
        MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", new byte[]{1, 2});

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> pdfService.upload(file));

        assertEquals("Only PDF files are allowed.", error.getReason());
    }

    // A text file renamed to .pdf should not be saved
    @Test
    void doesNotAcceptFakePdf() {
        MockMultipartFile file = new MockMultipartFile("file", "fake.pdf", "application/pdf", "hello".getBytes());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> pdfService.upload(file));

        assertEquals("Could not read this PDF.", error.getReason());
        verify(pdfFileRepository, never()).save(any());
    }
}
