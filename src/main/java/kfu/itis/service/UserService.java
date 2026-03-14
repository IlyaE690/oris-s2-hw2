package kfu.itis.service;

import kfu.itis.dto.UserDto;
import kfu.itis.dto.UserRequest;
import kfu.itis.model.Role;
import kfu.itis.model.User;
import kfu.itis.repository.RoleRepository;
import kfu.itis.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepositoryJpa;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public UserService(
                           UserRepository userRepositoryJpa,
                           PasswordEncoder passwordEncoder,
                           RoleRepository roleRepository) {
        this.userRepositoryJpa = userRepositoryJpa;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        List<User> usersJpa = userRepositoryJpa.findAll();

        return usersJpa.stream()
                .map(user -> new UserDto(
                        user.getId(),
                        user.getName(),
                        user.getLastname(),
                        user.getEmail()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto findById(Long id) {
        User user = userRepositoryJpa.findById(id).get();
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getLastname(),
                user.getEmail()
        );
    }

    @Transactional
    public void delete(Long id) {
        userRepositoryJpa.deleteById(id);
    }

    @Transactional
    public UserDto save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Optional<Role> existingRole = roleRepository.findByName("ROLE_USER");
        Role userRole;

        if (existingRole.isPresent()) {
            userRole = existingRole.get();
        } else {
            userRole = new Role();
            userRole.setName("ROLE_USER");
            userRole = roleRepository.save(userRole);
        }

        user.setRoles(List.of(userRole));

        User savedUser = userRepositoryJpa.saveAndFlush(user);

        return new UserDto(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getLastname(),
                savedUser.getEmail()
        );
    }

    @Transactional
    public UserDto update(User user) {
        User user1 = userRepositoryJpa.save(user);
        return new UserDto(
                user1.getId(),
                user1.getName(),
                user1.getLastname(),
                user1.getEmail()
        );
    }
}