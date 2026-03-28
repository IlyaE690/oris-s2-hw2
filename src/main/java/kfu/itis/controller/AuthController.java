//package kfu.itis.controller;
//
//import kfu.itis.model.User;
//import kfu.itis.service.UserService;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@Controller
//public class AuthController {
//    private final UserService userService;
//
//    public AuthController(UserService userService) {
//        this.userService = userService;
//    }
//
//    @GetMapping("/register")
//    public String showRegistrationForm() {
//        return "register";
//    }
//
//    @PostMapping("/register")
//    public String registerUser(@RequestParam(name="name") String name, @RequestParam(name="password") String password) {
//        User user = new User();
//        user.setName(name);
//        user.setPassword(password);
//        userService.save(user);
//        return "redirect:/login";
//    }
//}