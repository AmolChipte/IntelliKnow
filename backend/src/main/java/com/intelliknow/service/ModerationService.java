package com.intelliknow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ModerationService {

    private static final Logger log = LoggerFactory.getLogger(ModerationService.class);

    // Codes of Llama Guard: violent crimes, other crimes, sex crimes, child abuse,
    // weapons, hate, self-harm and sexual content
    private static final List<String> BLOCKED_CODES = List.of("S1", "S2", "S3", "S4", "S9", "S10", "S11", "S12");

    private final ChatClient ollamaClient;
    private final String moderationModel;

    // Takes the Ollama client and the safety model name from application.properties
    public ModerationService(ChatClient ollamaClient, @Value("${app.moderation-model}") String moderationModel) {
        this.ollamaClient = ollamaClient;
        this.moderationModel = moderationModel;
    }

    // Checks the user message before it goes to the AI
    public void checkInput(String question) {
        String code = findHarmfulCode(List.of(new UserMessage(question)));

        if (code.equals("S11")) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "I cannot help with this here. If you are thinking about hurting yourself, please talk to someone "
                            + "you trust or call a helpline. In India, call Tele-MANAS on 14416.");
        }
        if (!code.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "This message was blocked because it looks harmful.");
        }
    }

    // Checks the AI answer before it is shown to the user
    public void checkOutput(String question, String answer) {
        String code = findHarmfulCode(List.of(new UserMessage(question), new AssistantMessage(answer)));

        if (!code.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "The AI answer was blocked because it looks harmful.");
        }
    }

    // Llama Guard replies "safe", or "unsafe" with the codes on the next line, for example "S1,S9"
    private String findHarmfulCode(List<Message> messages) {
        String[] lines = askLlamaGuard(messages).strip().split("\n");
        if (lines[0].strip().equals("safe")) {
            return "";
        }

        // If the reply is not clear, we treat it as harmful
        if (lines.length < 2) {
            return "unknown";
        }

        for (String code : lines[1].split(",")) {
            if (BLOCKED_CODES.contains(code.strip())) {
                log.warn("Harmful content found: {}", code.strip());
                return code.strip();
            }
        }
        return "";
    }

    // Sends the messages to the safety model
    private String askLlamaGuard(List<Message> messages) {
        try {
            return ollamaClient.prompt()
                    .messages(messages)
                    .options(OllamaChatOptions.builder().model(moderationModel))
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Safety check failed", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Safety check did not run. Check that Ollama is running and " + moderationModel + " is downloaded.");
        }
    }
}
