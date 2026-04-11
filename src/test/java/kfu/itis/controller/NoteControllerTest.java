package kfu.itis.controller;

import kfu.itis.config.SecurityConfig;
import kfu.itis.model.Note;
import kfu.itis.model.Role;
import kfu.itis.model.User;
import kfu.itis.service.NoteService;
import kfu.itis.service.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NoteController.class)
@Import(SecurityConfig.class)
public class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService noteService;

    private User testUser;
    private CustomUserDetails userDetails;
    private Note testNote;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("testuser");
        testUser.setPassword("password");
        testUser.setRoles(List.of(new Role("ROLE_USER")));

        userDetails = new CustomUserDetails(testUser);

        testNote = new Note();
        testNote.setId(1L);
        testNote.setTitle("Test Note");
        testNote.setContent("Test Content");
        testNote.setAuthor(testUser);
        testNote.setPublic(true);
    }

    @Test
    public void myNotes_ReturnsNotesViewWithUserNotes() throws Exception {
        given(noteService.getNotesByUser(testUser)).willReturn(List.of(testNote));

        mockMvc.perform(get("/notes")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("notes"))
                .andExpect(model().attributeExists("notes"))
                .andExpect(model().attribute("notes", List.of(testNote)));
    }

    @Test
    public void myNotes_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/notes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void publicNotes_ReturnsPublicNotesView() throws Exception {
        given(noteService.getPublicNotes()).willReturn(List.of(testNote));

        mockMvc.perform(get("/notes/public"))
                .andExpect(status().isOk())
                .andExpect(view().name("public_notes"))
                .andExpect(model().attributeExists("notes"))
                .andExpect(model().attribute("notes", List.of(testNote)));
    }

    @Test
    public void showCreateForm_ReturnsNoteFormView() throws Exception {
        mockMvc.perform(get("/notes/create")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("note_form"))
                .andExpect(model().attributeExists("note"));
    }

    @Test
    public void createNote_Success_RedirectsToNotesWithSuccessMessage() throws Exception {
        given(noteService.createNote(any(Note.class))).willReturn(testNote);

        mockMvc.perform(post("/notes/create")
                        .with(csrf())
                        .with(user(userDetails))
                        .param("isPublic", "true")
                        .flashAttr("note", testNote))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("success"))
                .andExpect(flash().attribute("success", "Note created successfully"));

        verify(noteService).createNote(any(Note.class));
    }

    @Test
    public void createNote_Error_RedirectsToNotesWithErrorMessage() throws Exception {
        doThrow(new RuntimeException("Database error"))
                .when(noteService).createNote(any(Note.class));

        mockMvc.perform(post("/notes/create")
                        .with(csrf())
                        .with(user(userDetails))
                        .param("isPublic", "true")
                        .flashAttr("note", testNote))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    public void showEditForm_WhenAuthor_ReturnsEditFormWithNote() throws Exception {
        given(noteService.isAuthor(1L, testUser)).willReturn(true);
        given(noteService.findById(1L)).willReturn(Optional.of(testNote));

        mockMvc.perform(get("/notes/1/edit")
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("note_form"))
                .andExpect(model().attributeExists("note"))
                .andExpect(model().attribute("note", testNote));
    }

    @Test
    public void showEditForm_WhenNotAuthor_RedirectsToNotesWithError() throws Exception {
        given(noteService.isAuthor(1L, testUser)).willReturn(false);

        mockMvc.perform(get("/notes/1/edit")
                        .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("error"))
                .andExpect(flash().attribute("error", "You can only edit your own notes"));
    }

    @Test
    public void showEditForm_WhenNoteNotFound_RedirectsToNotesWithError() throws Exception {
        given(noteService.isAuthor(1L, testUser)).willReturn(true);
        given(noteService.findById(1L)).willReturn(Optional.empty());

        mockMvc.perform(get("/notes/1/edit")
                        .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("error"))
                .andExpect(flash().attribute("error", "Note not found"));
    }

    @Test
    public void updateNote_Error_RedirectsToNotesWithErrorMessage() throws Exception {
        Note updatedNote = new Note();
        updatedNote.setTitle("Updated Title");

        doThrow(new RuntimeException("You can only edit your own notes"))
                .when(noteService).updateNote(eq(1L), any(Note.class), eq(testUser));

        mockMvc.perform(post("/notes/1/edit")
                        .with(csrf())
                        .with(user(userDetails))
                        .param("isPublic", "false")
                        .flashAttr("note", updatedNote))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    public void deleteNote_Success_RedirectsToNotesWithSuccessMessage() throws Exception {
        doNothing().when(noteService).deleteNote(1L, testUser);

        mockMvc.perform(post("/notes/1/delete")
                        .with(csrf())
                        .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("success"))
                .andExpect(flash().attribute("success", "Note deleted successfully"));

        verify(noteService).deleteNote(1L, testUser);
    }

    @Test
    public void deleteNote_Error_RedirectsToNotesWithErrorMessage() throws Exception {
        doThrow(new RuntimeException("You can only delete your own notes"))
                .when(noteService).deleteNote(1L, testUser);

        mockMvc.perform(post("/notes/1/delete")
                        .with(csrf())
                        .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"))
                .andExpect(flash().attributeExists("error"));
    }


}