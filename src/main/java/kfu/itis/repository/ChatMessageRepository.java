package kfu.itis.repository;

import kfu.itis.model.ChatMessage;
import kfu.itis.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop50ByOrderBySentAtDesc();
    List<ChatMessage> findByAuthor(User author);

    @Query("select m from ChatMessage m where lower(m.content) like lower(concat('%', :query, '%')) order by m.sentAt desc")
    List<ChatMessage> searchByContent(String query);
}