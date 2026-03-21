package kfu.itis.controller;

import kfu.itis.model.Note;
import kfu.itis.repository.NoteRepository;
import kfu.itis.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/notes")
public class AdminNoteController {
    private final NoteRepository noteRepository;
    private final NoteService noteService;

    public AdminNoteController(NoteRepository noteRepository, NoteService noteService) {
        this.noteRepository = noteRepository;
        this.noteService = noteService;
    }

    @GetMapping()
    public List<Note> getNotes(){
        return noteRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteNote(@PathVariable Long id) {
        noteService.deleteNoteByAdmin(id);

    }
}
