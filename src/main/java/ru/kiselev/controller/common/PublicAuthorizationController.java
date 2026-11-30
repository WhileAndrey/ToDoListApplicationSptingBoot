package ru.kiselev.controller.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kiselev.entity.User;
import ru.kiselev.entity.UserRole;
import ru.kiselev.service.UserService;

@Controller
public class PublicAuthorizationController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PublicAuthorizationController(UserService userService,  PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @GetMapping("/login")
    public String getLoginPage(){
        return "public/authorization/login-page";
    }

    @GetMapping("/registration")
    public String getRegistrationPage(){
        return "public/authorization/registration-page";
    }

    @PostMapping("/registration")
    public String createUserAccount(@RequestParam(name = "name") String name,
                                    @RequestParam(name = "email") String email,
                                    @RequestParam(name="password") String password) {
        String encoded = passwordEncoder.encode(password);
        userService.save(new User(name, email, encoded, UserRole.USER));
        return "redirect:/login";
    }
}
