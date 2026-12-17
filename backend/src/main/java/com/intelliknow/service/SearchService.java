package com.intelliknow.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SearchService {

    private final VectorStore vectorStore;

    // Spring gives the PGVector store here
    public SearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // Finds the 8 parts of the documents that are closest to the question
    public List<Document> search(String question, UUID documentId) {
        SearchRequest.Builder request = SearchRequest.builder().query(question).topK(8);

        if (documentId != null) {
            request.filterExpression("documentId == '" + documentId + "'");
        }

        return vectorStore.similaritySearch(request.build());
    }

    // Adds the document text to the question before sending it to the AI
    public String buildPrompt(String question, List<Document> parts) {
        String text = "";
        for (Document part : parts) {
            text = text + "Page " + part.getMetadata().get("page_number") + ":\n" + part.getText() + "\n\n";
        }

        return """
                Answer the question using only the document text given below.
                If the answer is not in the text, say that you could not find it in the documents.
                If the user asks for questions or examples, copy them from the text and do not make new ones.
                The question can be a short reply to the earlier messages, like "yes" or "give me more".

                Document text:
                %s
                Question: %s
                """.formatted(text, question);
    }

    // Makes one line for each page, for example "java-notes.pdf, page 3"
    public String getSources(List<Document> parts) {
        List<String> sources = new ArrayList<>();
        for (Document part : parts) {
            String source = part.getMetadata().get("fileName") + ", page " + part.getMetadata().get("page_number");
            if (!sources.contains(source)) {
                sources.add(source);
            }
        }
        return String.join("\n", sources);
    }
}
