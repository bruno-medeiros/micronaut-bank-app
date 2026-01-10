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
        return new ArrayList<>(notes.values());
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
            existingNote.setText(text);
            existingNote.setUpdatedAt(java.time.LocalDateTime.now());
            return Optional.of(existingNote);
        }
        return Optional.empty();
    }

    public boolean deleteNote(Long id) {
        return notes.remove(id) != null;
    }
}
