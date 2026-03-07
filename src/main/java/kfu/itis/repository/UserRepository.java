package kfu.itis.repository;

import kfu.itis.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User save(User user);

    List<User> findAll();

    @Query(value = "delete from User u where u.id = ?1")
    void delete(long id);

    @Query(value = "select u from User u where u.id = ?1")
    Optional<User> findById(@Param("id")Long id);

    @Query(value = "select u from User u where u.username = ?1")
    Optional<User> findByUsername(String username);


}
