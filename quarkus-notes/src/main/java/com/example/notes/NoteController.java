package com.example.notes;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Optional;

@Path("/api/notes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NoteController {

    @Inject
    NoteService noteService;

    @GET
    public List<Note> getAllNotes() {
        return noteService.getAllNotes();
    }

    @GET
    @Path("/{id}")
    public Response getNoteById(@PathParam("id") Long id) {
        Optional<Note> note = noteService.getNoteById(id);
        if (note.isPresent()) {
            return Response.ok(note.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    public Response createNote(CreateNoteRequest request) {
        Note note = noteService.createNote(request.getText());
        return Response.status(Response.Status.CREATED).entity(note).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateNote(@PathParam("id") Long id, UpdateNoteRequest request) {
        Optional<Note> note = noteService.updateNote(id, request.getText());
        if (note.isPresent()) {
            return Response.ok(note.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteNote(@PathParam("id") Long id) {
        boolean deleted = noteService.deleteNote(id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
