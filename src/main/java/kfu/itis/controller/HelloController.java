package kfu.itis.controller;

import kfu.itis.dto.UserRequest;
import kfu.itis.model.User;
import kfu.itis.repository.UserRepository;
import kfu.itis.service.HelloService;
import kfu.itis.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Controller
public class HelloController {

    private final HelloService helloService;
    private final UserService userService;

    public HelloController(HelloService helloService,  UserService userService) {
        this.helloService = helloService;
        this.userService = userService;
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(required = false, name = "name") String name) {
        return helloService.sayHello(name);
    }



}
