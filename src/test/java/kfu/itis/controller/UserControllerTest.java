package kfu.itis.controller;

import kfu.itis.dto.CreateUserDto;
import kfu.itis.dto.UserDto;
import kfu.itis.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    public void getUsers_ReturnsUserList() throws Exception {
        UserDto userDto = new UserDto(1L, "Ivan", List.of());
        given(userService.getUsers()).willReturn(List.of(userDto));

        mockMvc.perform(get("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user("user").roles("USER", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Ivan"));
    }

    @Test
    public void showRegistrationForm_ReturnsRegisterView() throws Exception {
        mockMvc.perform(get("/register")
                        .with(user("user").roles("USER", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    public void registerUser_Success_RedirectsToLogin() throws Exception {
        doNothing().when(userService).createUser(any(CreateUserDto.class));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "testuser")
                        .param("email", "test@example.com")
                        .param("password", "password123")
                        .with(user("user").roles("USER", "ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    public void registerUser_Error_RedirectsToRegister() throws Exception {
        doNothing().when(userService).createUser(any(CreateUserDto.class));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "testuser")
                        .param("email", "test@example.com")
                        .param("password", "password123")
                        .with(user("testuser").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void verifyUser_Success_RedirectsToLogin() throws Exception {
        given(userService.verifyUser("valid-code")).willReturn(true);

        mockMvc.perform(get("/verification").param("code", "valid-code")
                        .with(user("user").roles("USER", "ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    public void verifyUser_Failure_RedirectsToRegister() throws Exception {
        given(userService.verifyUser("invalid-code")).willReturn(false);

        mockMvc.perform(get("/verification").param("code", "invalid-code")
                        .with(user("user").roles("USER", "ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andExpect(flash().attributeExists("error"));
    }
}