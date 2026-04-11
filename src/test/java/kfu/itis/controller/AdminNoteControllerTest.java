package kfu.itis.controller;

import kfu.itis.repository.NoteRepository;
import kfu.itis.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminNoteController.class)
public class AdminNoteControllerTest {
    @MockitoBean
    private NoteRepository noteRepository;

    @MockitoBean
    private NoteService noteService;

    @Autowired
    private MockMvc mockMvc;


}
