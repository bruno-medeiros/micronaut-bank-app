package com.example.notes;

import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@Controller("/api/notes")
public class NoteController {

    @Inject
    private NoteService noteService;

    @Get
    public List<Note> getAllNotes() {
        return noteService.getAllNotes();
    }

    @Get("/{id}")
    public Optional<Note> getNoteById(Long id) {
        return noteService.getNoteById(id);
    }

    @Post
    @Status(HttpStatus.CREATED)
    public Note createNote(@Body CreateNoteRequest request) {
        return noteService.createNote(request.getText());
    }

    @Put("/{id}")
    public Optional<Note> updateNote(Long id, @Body UpdateNoteRequest request) {
        return noteService.updateNote(id, request.getText());
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void deleteNote(Long id) {
        noteService.deleteNote(id);
    }
}
