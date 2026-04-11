package kfu.itis.controller;

import kfu.itis.dto.CreateUserDto;
import kfu.itis.dto.UserDto;
import kfu.itis.model.User;
import kfu.itis.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users")
    public String createUser(@RequestBody CreateUserDto createUserDto) {
        userService.createUser(createUserDto);
        return "success_sign_up";
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String password,
                               RedirectAttributes redirectAttributes) {
        CreateUserDto createUserDto = new CreateUserDto(name, password, email);
        try {
            userService.createUser(createUserDto);
            redirectAttributes.addFlashAttribute("message",
                    "Регистрация успешна! Пожалуйста, проверьте вашу почту для подтверждения аккаунта.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка регистрации: " + e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/verification")
    public String verifyUser(@RequestParam("code") String code, RedirectAttributes redirectAttributes) {
        boolean verified = userService.verifyUser(code);

        if (verified) {
            redirectAttributes.addFlashAttribute("message",
                    "Email успешно подтвержден.");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("error",
                    "Неверный код подтверждения или аккаунт уже подтвержден");
            return "redirect:/register";
        }
    }

    @ResponseBody
    @GetMapping("/users")
    public List<UserDto> getUsers() {
        return userService.getUsers();
    }
}