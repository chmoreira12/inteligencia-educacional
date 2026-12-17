package com.educationalintelligence.model;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Profile("local-ai")
public final class OllamaModelAdapter implements ModelPort {
    private final ChatModel chatModel;

    public OllamaModelAdapter(ChatModel chatModel) {
        this.chatModel = Objects.requireNonNull(chatModel);
    }

    @Override
    public String complete(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("prompt is required");
        }
        String answer = chatModel.call(prompt);
        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException("Empty model response");
        }
        return answer;
    }
}
