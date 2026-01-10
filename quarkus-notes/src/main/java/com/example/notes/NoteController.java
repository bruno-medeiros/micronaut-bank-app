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
        return noteService.getNoteById(id)
                .map(note -> Response.ok(note).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createNote(CreateNoteRequest request) {
        Note note = noteService.createNote(request.text());
        return Response.status(Response.Status.CREATED).entity(note).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateNote(@PathParam("id") Long id, UpdateNoteRequest request) {
        return noteService.updateNote(id, request.text())
                .map(note -> Response.ok(note).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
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
