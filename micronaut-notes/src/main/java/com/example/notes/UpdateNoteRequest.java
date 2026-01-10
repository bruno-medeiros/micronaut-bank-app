package com.example.notes;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

@Serdeable
public class UpdateNoteRequest {
    @NotBlank
    private String text;

    public UpdateNoteRequest() {
    }

    public UpdateNoteRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
