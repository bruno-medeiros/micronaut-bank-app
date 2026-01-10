package com.example.notes;

import jakarta.inject.Singleton;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Singleton
public class NoteService {
    private final Map<Long, Note> notes = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Note> getAllNotes() {
        return List.copyOf(notes.values());
    }

    public Optional<Note> getNoteById(Long id) {
        return Optional.ofNullable(notes.get(id));
    }

    public Note createNote(String text) {
        Long id = idGenerator.getAndIncrement();
        Note note = new Note(id, text);
        notes.put(id, note);
        return note;
    }

    public Optional<Note> updateNote(Long id, String text) {
        Note existingNote = notes.get(id);
        if (existingNote != null) {
            Note updatedNote = new Note(
                    existingNote.id(),
                    text,
                    existingNote.createdAt(),
                    java.time.LocalDateTime.now()
            );
            notes.put(id, updatedNote);
            return Optional.of(updatedNote);
        }
        return Optional.empty();
    }

    public boolean deleteNote(Long id) {
        return notes.remove(id) != null;
    }
}
