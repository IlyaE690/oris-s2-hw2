package kfu.itis.service;

import kfu.itis.model.Note;
import kfu.itis.model.User;
import kfu.itis.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> getNotesByUser(User user) {
        Optional<List<Note>> notes = noteRepository.findByAuthor(user);
        return notes.orElse(new ArrayList<>());
    }

    public List<Note> getPublicNotes() {
        Optional<List<Note>> notes = noteRepository.findByIsPublicTrue();
        return notes.orElse(new ArrayList<>());
    }

    public Note createNote(Note note) {
        return noteRepository.save(note);
    }

    public Optional<Note> findById(Long id) {
        return noteRepository.findById(id);
    }

    public Note updateNote(Long id, Note updatedNote, User currentUser) {
        Note existingNote = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!existingNote.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only edit your own notes");
        }

        existingNote.setTitle(updatedNote.getTitle());
        existingNote.setContent(updatedNote.getContent());
        existingNote.setPublic(updatedNote.isPublic());

        return noteRepository.save(existingNote);
    }

    public void deleteNote(Long id, User currentUser) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!note.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own notes");
        }

        noteRepository.deleteById(id);
    }

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    public void deleteNoteByAdmin(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        noteRepository.deleteById(id);
    }

    public boolean isAuthor(Long noteId, User user) {
        return noteRepository.findById(noteId)
                .map(note -> note.getAuthor().getId().equals(user.getId()))
                .orElse(false);
    }
}