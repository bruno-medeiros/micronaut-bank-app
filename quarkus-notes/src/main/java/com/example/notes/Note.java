package com.example.notes;

import java.time.LocalDateTime;
import java.util.Objects;

public record Note(
        Long id,
        String text,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Note(Long id, String text) {
        this(id, text, LocalDateTime.now(), LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof Note note && Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
