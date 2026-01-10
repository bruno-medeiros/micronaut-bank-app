package com.example.notes;

import jakarta.inject.Singleton;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Singleton
public class NoteService {
    private final Map<Long, Note> notes = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Note> findAll() {
        return new ArrayList<>(notes.values());
    }

    public Optional<Note> findById(Long id) {
        return Optional.ofNullable(notes.get(id));
    }

    public Note create(String text) {
        Long id = idGenerator.getAndIncrement();
        Note note = new Note(id, text);
        notes.put(id, note);
        return note;
    }

    public Optional<Note> update(Long id, String text) {
        Note note = notes.get(id);
        if (note != null) {
            note.setText(text);
            note.setUpdatedAt(LocalDateTime.now());
            return Optional.of(note);
        }
        return Optional.empty();
    }

    public boolean delete(Long id) {
        return notes.remove(id) != null;
    }
}
