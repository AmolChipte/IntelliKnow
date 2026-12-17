package com.intelliknow.controller;

import com.intelliknow.dto.ChatAnswerResponse;
import com.intelliknow.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    private final String body = """
            {"message": "Hello", "provider": "ollama", "useDocuments": false}
            """;

    // A normal question should return status 200 and the answer
    @Test
    void returnsAnswer() throws Exception {
        when(chatService.sendMessage(any())).thenReturn(new ChatAnswerResponse(UUID.randomUUID(), "Hi", "", 10, 5));

        mockMvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Hi"));
    }

    // The frontend should get the status code and the error message
    @Test
    void returnsErrorMessage() throws Exception {
        when(chatService.sendMessage(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Ollama did not answer."));

        mockMvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Ollama did not answer."));
    }
}
