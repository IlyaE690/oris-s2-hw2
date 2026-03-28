package kfu.itis.controller;

import kfu.itis.model.Note;
import kfu.itis.model.User;
import kfu.itis.service.security.CustomUserDetails;
import kfu.itis.service.NoteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public String myNotes(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        model.addAttribute("notes", noteService.getNotesByUser(user));
        return "notes";
    }

    @GetMapping("/public")
    public String publicNotes(Model model) {
        model.addAttribute("notes", noteService.getPublicNotes());
        return "public_notes";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("note", new Note());
        return "note_form";
    }

    @PostMapping("/create")
    public String createNote(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @ModelAttribute Note note,
                             @RequestParam("isPublic") boolean isPublic,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userDetails.getUser();
            note.setAuthor(user);
            note.setPublic(isPublic);
            noteService.createNote(note);
            redirectAttributes.addFlashAttribute("success", "Note created successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create note: " + e.getMessage());
        }
        return "redirect:/notes";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @PathVariable("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = userDetails.getUser();

        if (!noteService.isAuthor(id, user)) {
            redirectAttributes.addFlashAttribute("error", "You can only edit your own notes");
            return "redirect:/notes";
        }

        Note note = noteService.findById(id).orElse(null);
        if (note == null) {
            redirectAttributes.addFlashAttribute("error", "Note not found");
            return "redirect:/notes";
        }

        model.addAttribute("note", note);
        return "note_form";
    }

    @PostMapping("/{id}/edit")
    public String updateNote(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PathVariable("id") Long id,
                             @ModelAttribute Note updatedNote,
                             @RequestParam("isPublic") boolean isPublic,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userDetails.getUser();
            updatedNote.setPublic(isPublic);
            noteService.updateNote(id, updatedNote, user);
            redirectAttributes.addFlashAttribute("success", "Note updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/notes";
    }

    @PostMapping("/{id}/delete")
    public String deleteNote(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PathVariable("id") Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userDetails.getUser();
            noteService.deleteNote(id, user);
            redirectAttributes.addFlashAttribute("success", "Note deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/notes";
    }
}