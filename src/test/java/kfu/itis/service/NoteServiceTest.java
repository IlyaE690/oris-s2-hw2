package kfu.itis.service;

import kfu.itis.model.Note;
import kfu.itis.model.User;
import kfu.itis.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    private User user;
    private Note note;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("testuser");

        note = new Note();
        note.setId(1L);
        note.setTitle("Test Note");
        note.setContent("Test Content");
        note.setAuthor(user);
        note.setPublic(true);
    }

    @Test
    public void getNotesByUser_ReturnsNotesList() {
        given(noteRepository.findByAuthor(user)).willReturn(Optional.of(List.of(note)));

        List<Note> result = noteService.getNotesByUser(user);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Note");
    }

    @Test
    public void getNotesByUser_WhenNoNotes_ReturnsEmptyList() {
        given(noteRepository.findByAuthor(user)).willReturn(Optional.empty());

        List<Note> result = noteService.getNotesByUser(user);

        assertThat(result).isEmpty();
    }

    @Test
    public void getPublicNotes_ReturnsPublicNotesList() {
        given(noteRepository.findByIsPublicTrue()).willReturn(Optional.of(List.of(note)));

        List<Note> result = noteService.getPublicNotes();

        assertThat(result).hasSize(1);
    }

    @Test
    public void createNote_SavesAndReturnsNote() {
        given(noteRepository.save(any(Note.class))).willReturn(note);

        Note result = noteService.createNote(note);

        assertThat(result).isEqualTo(note);
        verify(noteRepository).save(note);
    }

    @Test
    public void findById_ReturnsNoteWhenExists() {
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        Optional<Note> result = noteService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    public void findById_ReturnsEmptyWhenNotExists() {
        given(noteRepository.findById(99L)).willReturn(Optional.empty());

        Optional<Note> result = noteService.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    public void updateNote_UpdatesAndReturnsNote() {
        Note updatedNote = new Note();
        updatedNote.setTitle("Updated Title");
        updatedNote.setContent("Updated Content");
        updatedNote.setPublic(false);

        given(noteRepository.findById(1L)).willReturn(Optional.of(note));
        given(noteRepository.save(any(Note.class))).willReturn(note);

        Note result = noteService.updateNote(1L, updatedNote, user);

        assertThat(result).isNotNull();
        verify(noteRepository).save(any(Note.class));
    }

    @Test
    public void updateNote_WhenNotAuthor_ThrowsException() {
        User otherUser = new User();
        otherUser.setId(2L);

        Note updatedNote = new Note();
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        assertThatThrownBy(() -> noteService.updateNote(1L, updatedNote, otherUser))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("You can only edit your own notes");
    }

    @Test
    public void deleteNote_DeletesWhenAuthor() {
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        noteService.deleteNote(1L, user);

        verify(noteRepository).deleteById(1L);
    }

    @Test
    public void deleteNote_WhenNotAuthor_ThrowsException() {
        User otherUser = new User();
        otherUser.setId(2L);
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        assertThatThrownBy(() -> noteService.deleteNote(1L, otherUser))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("You can only delete your own notes");
    }

    @Test
    public void getAllNotes_ReturnsAllNotes() {
        given(noteRepository.findAll()).willReturn(List.of(note));

        List<Note> result = noteService.getAllNotes();

        assertThat(result).hasSize(1);
    }

    @Test
    public void deleteNoteByAdmin_DeletesNote() {
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        noteService.deleteNoteByAdmin(1L);

        verify(noteRepository).deleteById(1L);
    }

    @Test
    public void isAuthor_ReturnsTrueWhenUserIsAuthor() {
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        boolean result = noteService.isAuthor(1L, user);

        assertThat(result).isTrue();
    }

    @Test
    public void isAuthor_ReturnsFalseWhenUserIsNotAuthor() {
        User otherUser = new User();
        otherUser.setId(2L);
        given(noteRepository.findById(1L)).willReturn(Optional.of(note));

        boolean result = noteService.isAuthor(1L, otherUser);

        assertThat(result).isFalse();
    }
}