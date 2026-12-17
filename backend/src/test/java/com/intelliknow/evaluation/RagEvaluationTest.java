package com.intelliknow.evaluation;

import com.intelliknow.service.SearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the real database, Ollama and Gemini, so it runs only when RUN_EVALUATION is true
// Ollama writes the answer and Gemini checks it
// It starts with the main method, so the time zone is set before connecting to the database
@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@EnabledIfEnvironmentVariable(named = "RUN_EVALUATION", matches = "true")
class RagEvaluationTest {

    // A new random id, so the data of real PDFs is not touched
    private static final UUID TEST_ID = UUID.randomUUID();

    @Autowired
    private SearchService searchService;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ChatClient ollamaClient;

    @Autowired
    private GoogleGenAiChatModel geminiModel;

    // Adds two small notes for testing
    @BeforeEach
    void addNotes() {
        deleteNotes();
        vectorStore.add(List.of(
                makeNote("The library opens at 9 am and closes at 6 pm. It is closed on Sunday.", 1),
                makeNote("A student can borrow 3 books for 14 days. The late fee is 2 rupees per day.", 2)));
    }

    // Removes the test notes
    @AfterEach
    void deleteNotes() {
        vectorStore.delete("documentId == '" + TEST_ID + "'");
    }

    // The answer should match the question and the chunks
    @Test
    void answerIsRelevant() {
        String question = "How many books can a student borrow?";
        List<Document> parts = searchService.search(question, TEST_ID);
        String answer = askOllama(question, parts);

        RelevancyEvaluator evaluator = new RelevancyEvaluator(ChatClient.builder(geminiModel));
        boolean passed = evaluator.evaluate(new EvaluationRequest(question, parts, answer)).isPass();

        assertTrue(passed, "Answer is not relevant: " + answer);
    }

    // Everything in the answer should be present in the chunks
    @Test
    void answerIsFromDocument() {
        String question = "What is the late fee for a book?";
        List<Document> parts = searchService.search(question, TEST_ID);
        String answer = askOllama(question, parts);

        assertTrue(isFactCorrect(parts, answer), "Answer is not from the document: " + answer);
    }

    // Makes sure that the fact checker can catch a wrong answer
    @Test
    void wrongAnswerFails() {
        List<Document> parts = searchService.search("What is the late fee?", TEST_ID);

        assertFalse(isFactCorrect(parts, "The late fee is 50 rupees per day."));
    }

    // Asks Gemini if the chunks support the answer
    private boolean isFactCorrect(List<Document> parts, String answer) {
        FactCheckingEvaluator evaluator = FactCheckingEvaluator.builder(ChatClient.builder(geminiModel)).build();
        return evaluator.evaluate(new EvaluationRequest(parts, answer)).isPass();
    }

    // Uses the same prompt as the real app
    private String askOllama(String question, List<Document> parts) {
        return ollamaClient.prompt().user(searchService.buildPrompt(question, parts)).call().content();
    }

    // Makes one chunk like the ones from a PDF
    private Document makeNote(String text, int page) {
        return new Document(text, Map.of(
                "documentId", TEST_ID.toString(), "fileName", "library.pdf", "page_number", page));
    }
}
