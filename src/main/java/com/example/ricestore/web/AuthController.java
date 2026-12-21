package com.example.ricestore.web;

import com.example.ricestore.model.User;
import com.example.ricestore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String name, @RequestParam String email,
                         @RequestParam String password, @RequestParam String confirm,
                         HttpServletRequest req, Model model) {
        String error = null;
        if (name.isBlank() || email.isBlank()) error = "Name and email are required.";
        else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) error = "Enter a valid email address.";
        else if (password.length() < 8) error = "Password must be at least 8 characters.";
        else if (!password.equals(confirm)) error = "Passwords do not match.";

        Optional<User> created = error == null ? auth.signup(name, email, password) : Optional.empty();
        if (error == null && created.isEmpty()) error = "That email is already registered.";

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("name", name);
            model.addAttribute("email", email);
            return "signup";
        }
        startSession(req, created.get());
        return "redirect:/shop";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest req, Model model) {
        Optional<User> user = auth.login(email, password);
        if (user.isEmpty()) {
            model.addAttribute("error", "Invalid email or password.");
            model.addAttribute("email", email);
            return "login";
        }
        startSession(req, user.get());
        return "redirect:/shop";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private void startSession(HttpServletRequest req, User user) {
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();            // prevents session fixation
        HttpSession s = req.getSession(true);
        s.setAttribute(AuthInterceptor.USER_EMAIL, user.getEmail());
        s.setAttribute(AuthInterceptor.USER_NAME, user.getName());
    }
}
