package com.educationalintelligence.model;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OllamaModelAdapterTest {
    @Test
    void delegatesToModelAndReturnsText() {
        ChatModel model = mock(ChatModel.class);
        when(model.call("synthetic prompt")).thenReturn("synthetic response");
        assertEquals("synthetic response", new OllamaModelAdapter(model).complete("synthetic prompt"));
    }

    @Test
    void rejectsBlankPromptAndEmptyResponse() {
        ChatModel model = mock(ChatModel.class);
        var adapter = new OllamaModelAdapter(model);
        assertThrows(IllegalArgumentException.class, () -> adapter.complete(" "));
        verifyNoInteractions(model);
        when(model.call("valid")).thenReturn("");
        assertThrows(IllegalStateException.class, () -> adapter.complete("valid"));
    }
}
