package com.example.notes;

import io.micronaut.core.annotation.Introspected;

@Introspected
public class UpdateNoteRequest {
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
