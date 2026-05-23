package kfu.itis.service;

import kfu.itis.model.ChatMessage;
import kfu.itis.model.User;
import kfu.itis.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;

    public ChatMessageService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    public ChatMessage save(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getRecentMessages() {
        List<ChatMessage> messages = chatMessageRepository.findTop50ByOrderBySentAtDesc();
        messages.sort(Comparator.comparing(ChatMessage::getSentAt));
        return messages;
    }

    public List<ChatMessage> getMessagesByAuthor(User author) {
        return chatMessageRepository.findByAuthor(author);
    }

    public List<ChatMessage> getAll() {
        return chatMessageRepository.findAll();
    }

    public void deleteOwn(Long id, User user) {
        ChatMessage message = chatMessageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        if (!message.getAuthor().getId().equals(user.getId())) {
            throw new RuntimeException("You can only delete your own messages");
        }
        chatMessageRepository.delete(message);
    }

    public void deleteByAdmin(Long id) {
        if (!chatMessageRepository.existsById(id)) {
            throw new RuntimeException("Message not found");
        }
        chatMessageRepository.deleteById(id);
    }
}
