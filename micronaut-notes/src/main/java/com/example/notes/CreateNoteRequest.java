package com.example.notes;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

@Serdeable
public class CreateNoteRequest {
    @NotBlank
    private String text;

    public CreateNoteRequest() {
    }

    public CreateNoteRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
