package kfu.itis.repository;

import kfu.itis.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private final SessionFactory sessionFactory;

    public UserRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        try {
            return sessionFactory.getCurrentSession();
        } catch (Exception e) {
            return sessionFactory.openSession();
        }
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return getCurrentSession()
                .createQuery("from User", User.class)
                .list();
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(User.class, id));
    }

    @Transactional
    public void save(User user) {
        getCurrentSession().persist(user);
    }

    @Transactional
    public void update(User user) {
        getCurrentSession().merge(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = getCurrentSession().get(User.class, id);
        if (user != null) {
            getCurrentSession().remove(user);
        }
    }
}