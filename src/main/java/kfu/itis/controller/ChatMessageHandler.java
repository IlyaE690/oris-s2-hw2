package kfu.itis.controller;

import kfu.itis.dto.ChatMessagePayload;
import kfu.itis.model.ChatMessage;
import kfu.itis.model.User;
import kfu.itis.repository.UserRepository;
import kfu.itis.service.ChatMessageService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
public class ChatMessageHandler {
    private final ChatMessageService chatMessageService;
    private final UserRepository userRepository;

    public ChatMessageHandler(ChatMessageService chatMessageService, UserRepository userRepository) {
        this.chatMessageService = chatMessageService;
        this.userRepository = userRepository;
    }

    @MessageMapping("/send")
    @SendTo("/topic/messages")
    public ChatMessage send(ChatMessagePayload payload, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage message = new ChatMessage();
        message.setContent(payload.getContent());
        message.setAuthor(user);
        return chatMessageService.save(message);
    }
}