package com.example.notes;

import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@Controller("/notes")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @Get
    public List<Note> getAllNotes() {
        return noteService.findAll();
    }

    @Get("/{id}")
    public Optional<Note> getNote(Long id) {
        return noteService.findById(id);
    }

    @Post
    @Status(HttpStatus.CREATED)
    public Note createNote(@Body @Valid CreateNoteRequest request) {
        return noteService.create(request.getText());
    }

    @Put("/{id}")
    public Optional<Note> updateNote(Long id, @Body @Valid UpdateNoteRequest request) {
        return noteService.update(id, request.getText());
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void deleteNote(Long id) {
        noteService.delete(id);
    }
}
