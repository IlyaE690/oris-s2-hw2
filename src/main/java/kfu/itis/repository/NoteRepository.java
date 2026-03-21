package kfu.itis.repository;

import kfu.itis.model.Note;
import kfu.itis.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<List<Note>> findByAuthor(User user);
    Optional<List<Note>> findByIsPublicTrue();

    @Query("select n from Note n where n.author = :user order by n.createdAt desc")
    Optional<List<Note>> findByAuthorOrderByCreatedAtDesc(User user);


}
