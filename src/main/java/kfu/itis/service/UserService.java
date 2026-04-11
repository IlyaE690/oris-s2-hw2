package kfu.itis.service;

import kfu.itis.config.properties.MailProperties;
import kfu.itis.dto.CreateUserDto;
import kfu.itis.dto.UserDto;
import kfu.itis.model.Role;
import kfu.itis.model.User;
import kfu.itis.repository.RoleRepository;
import kfu.itis.repository.UserRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailProperties mailProperties;
    private final JavaMailSender mailSender;

    public UserService(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JavaMailSender mailSender, MailProperties mailProperties) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailProperties = mailProperties;
        this.mailSender = mailSender;
    }

    @Transactional(readOnly = true)
    public List<UserDto> getUsers() {
        List<User> usersJpa = userRepository.findAll();
        return usersJpa.stream()
                .map(user -> new UserDto(
                        user.getId(),
                        user.getName(),
                        user.getRoles()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto findById(Long id) {
        User user = userRepository.findById(id).get();
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getRoles()
        );
    }

    @Transactional
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional
    public UserDto save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role newRole = new Role("ROLE_USER");
                    return roleRepository.save(newRole);
                });

        List<Role> roles = new ArrayList<>();
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.saveAndFlush(user);
        return new UserDto(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getRoles()
        );
    }

    @Transactional
    public UserDto update(User user) {
        User user1 = userRepository.save(user);
        return new UserDto(
                user1.getId(),
                user1.getName(),
                user1.getRoles()
        );
    }

    public void createUser(CreateUserDto createUserDto) {
        User user = new User();
        user.setName(createUserDto.username());
        user.setPassword(passwordEncoder.encode(createUserDto.password()));
        user.setEmail(createUserDto.email());
        String verificationCode = UUID.randomUUID().toString();
        user.setVerificationCode(verificationCode);
        user.setVerified(false);
        userRepository.save(user);

        sendVerificationMail(createUserDto, verificationCode);
    }

    @Transactional
    public boolean verifyUser(String verificationCode) {
        User user = userRepository.findByVerificationCode(verificationCode)
                .orElse(null);

        if (user != null && !user.isVerified()) {
            user.setVerified(true);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    private void sendVerificationMail(CreateUserDto createUserDto, String verificationCode) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
        String content = mailProperties.content();
        try {
            mimeMessageHelper.setFrom(mailProperties.from(), mailProperties.sender());
            mimeMessageHelper.setTo(createUserDto.email());
            mimeMessageHelper.setSubject(mailProperties.subject());

            content = content.replace("$name", createUserDto.username());
            content = content.replace("$url", mailProperties.baseUrl() +
                    "/verification?code=" + verificationCode);

            mimeMessageHelper.setText(content, true);

            mailSender.send(mimeMessage);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}