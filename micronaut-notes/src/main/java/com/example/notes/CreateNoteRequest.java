package com.example.notes;

import io.micronaut.core.annotation.Introspected;

@Introspected
public record CreateNoteRequest(String text) {
}
