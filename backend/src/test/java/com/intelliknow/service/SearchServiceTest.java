package com.intelliknow.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class SearchServiceTest {

    private final SearchService searchService = new SearchService(mock(VectorStore.class));

    private final Document page1 = new Document("Java has classes", Map.of("fileName", "java.pdf", "page_number", 1));
    private final Document page12 = new Document("Java has loops", Map.of("fileName", "java.pdf", "page_number", 12));

    // Two parts from the same page should give only one source
    @Test
    void showsEachPageOnce() {
        String sources = searchService.getSources(List.of(page12, page1, page1));

        assertEquals("java.pdf, page 12\njava.pdf, page 1", sources);
    }

    // The prompt should have both the PDF text and the question
    @Test
    void addsDocumentTextToPrompt() {
        String prompt = searchService.buildPrompt("What does Java have?", List.of(page1));

        assertTrue(prompt.contains("Java has classes"));
        assertTrue(prompt.contains("What does Java have?"));
    }
}
