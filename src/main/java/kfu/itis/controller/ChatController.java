package kfu.itis.controller;

import kfu.itis.model.ChatMessage;
import kfu.itis.model.User;
import kfu.itis.service.ChatMessageService;
import kfu.itis.service.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final ChatMessageService chatMessageService;

    public ChatController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @GetMapping
    public String chat(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("messages", chatMessageService.getRecentMessages());
        return "chat";
    }

    @GetMapping("/public")
    public String publicChat(Model model) {
        model.addAttribute("messages", chatMessageService.getRecentMessages());
        return "public_chat";
    }

    @GetMapping("/my")
    public String myMessages(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        model.addAttribute("messages", chatMessageService.getMessagesByAuthor(user));
        return "my_messages";
    }

    @PostMapping("/{id}/delete")
    public String deleteOwn(@PathVariable Long id,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            chatMessageService.deleteOwn(id, userDetails.getUser());
            redirectAttributes.addFlashAttribute("success", "Message deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chat/my";
    }
}