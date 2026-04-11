package kfu.itis.service;

import kfu.itis.config.properties.MailProperties;
import kfu.itis.dto.CreateUserDto;
import kfu.itis.dto.UserDto;
import kfu.itis.model.Role;
import kfu.itis.model.User;
import kfu.itis.repository.RoleRepository;
import kfu.itis.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.mail.internet.MimeMessage;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MailProperties mailProperties;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private UserService userService;

    private User user;
    private Role userRole;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("testuser");
        user.setPassword("password");
        user.setEmail("test@example.com");

        userRole = new Role("ROLE_USER");

    }

    private void setupMailStubs() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(mailProperties.from()).thenReturn("noreply@example.com");
        when(mailProperties.sender()).thenReturn("Test App");
        when(mailProperties.subject()).thenReturn("Verify your email");
        when(mailProperties.content()).thenReturn("Hello $name, click $url to verify");
        when(mailProperties.baseUrl()).thenReturn("http://localhost:8080");
    }

    @Test
    public void getUsers_ReturnsListOfUserDtos() {
        user.setRoles(List.of(userRole));
        given(userRepository.findAll()).willReturn(List.of(user));

        List<UserDto> result = userService.getUsers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("testuser");
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    public void findById_ReturnsUserDto() {
        user.setRoles(List.of(userRole));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        UserDto result = userService.findById(1L);

        assertThat(result.getName()).isEqualTo("testuser");
    }

    @Test
    public void delete_DeletesUserById() {
        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    public void save_EncodesPasswordAndSavesUser() {
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");
        given(roleRepository.findByName("ROLE_USER")).willReturn(Optional.of(userRole));
        given(userRepository.saveAndFlush(any(User.class))).willReturn(user);

        UserDto result = userService.save(user);

        assertThat(result).isNotNull();
        verify(passwordEncoder).encode("password");
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    public void save_CreatesRoleIfNotExists() {
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");
        given(roleRepository.findByName("ROLE_USER")).willReturn(Optional.empty());
        given(roleRepository.save(any(Role.class))).willReturn(userRole);
        given(userRepository.saveAndFlush(any(User.class))).willReturn(user);

        userService.save(user);

        verify(roleRepository).save(any(Role.class));
    }

    @Test
    public void update_UpdatesAndReturnsUserDto() {
        user.setRoles(List.of(userRole));
        given(userRepository.save(any(User.class))).willReturn(user);

        UserDto result = userService.update(user);

        assertThat(result).isNotNull();
        verify(userRepository).save(user);
    }

    @Test
    public void createUser_SavesUserWithVerificationCode() {
        setupMailStubs();
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");

        CreateUserDto createUserDto = new CreateUserDto("testuser", "password", "test@example.com");
        userService.createUser(createUserDto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getName()).isEqualTo("testuser");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(savedUser.getVerificationCode()).isNotNull();
        assertThat(savedUser.isVerified()).isFalse();
    }

    @Test
    public void verifyUser_WhenValidCode_VerifiesUser() {
        user.setVerified(false);
        user.setVerificationCode("valid-code");
        given(userRepository.findByVerificationCode("valid-code")).willReturn(Optional.of(user));

        boolean result = userService.verifyUser("valid-code");

        assertThat(result).isTrue();
        verify(userRepository).save(user);
        assertThat(user.isVerified()).isTrue();
    }

    @Test
    public void verifyUser_WhenInvalidCode_ReturnsFalse() {
        given(userRepository.findByVerificationCode("invalid-code")).willReturn(Optional.empty());

        boolean result = userService.verifyUser("invalid-code");

        assertThat(result).isFalse();
        verify(userRepository, never()).save(any());
    }

    @Test
    public void verifyUser_WhenAlreadyVerified_ReturnsFalse() {
        user.setVerified(true);
        given(userRepository.findByVerificationCode("code")).willReturn(Optional.of(user));

        boolean result = userService.verifyUser("code");

        assertThat(result).isFalse();
    }
}