//package kfu.itis.controller;
//
//import kfu.itis.dto.UserDto;
//import kfu.itis.dto.UserRequest;
//import kfu.itis.service.UserService;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//@Controller
//@RequestMapping("/users")
//public class UserController {
//
//    private final UserService service;
//
//    public UserController(UserService service) {
//        this.service = service;
//    }
//
//    @GetMapping
//    public String list(Model model) {
//        model.addAttribute("users", service.getAll());
//        return "list";
//    }
//
//    @GetMapping("/new")
//    public String newForm(Model model) {
//        model.addAttribute("user", new UserRequest());
//        return "form";
//    }
//
//    @PostMapping
//    public String create(@ModelAttribute UserRequest request) {
//        service.create(request);
//        return "redirect:/users";
//    }
//
//    @GetMapping("/{id}/edit")
//    public String editForm(@PathVariable(name = "id") Long id, Model model) {
//        UserDto user = service.getById(id);
//        UserRequest request = new UserRequest();
//        request.setUsername(user.getUsername());
//        model.addAttribute("user", request);
//        model.addAttribute("id", id);
//        return "form";
//    }
//
//    @PostMapping("/{id}")
//    public String update(@PathVariable(name = "id") Long id, @ModelAttribute UserRequest request) {
//        service.update(id, request);
//        return "redirect:/users";
//    }
//
//    @PostMapping("/{id}/delete")
//    public String delete(@PathVariable(name = "id") Long id) {
//        service.delete(id);
//        return "redirect:/users";
//    }
//}