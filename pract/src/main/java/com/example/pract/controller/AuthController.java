package com.example.pract.controller;

import com.example.pract.model.Role;
import com.example.pract.model.User;
import com.example.pract.repository.RoleRepository;
import com.example.pract.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @ModelAttribute("user") @Valid User user,
            BindingResult bindingResult,
            @RequestParam("passwordConfirm") String passwordConfirm,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        if (!user.getPassword().equals(passwordConfirm)) {
            model.addAttribute("passwordError", "Пароли не совпадают");
            return "register";
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("usernameError", "Такой логин уже существует");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role roleUser = roleRepository.findByName("ROLE_USER")
                .orElseThrow();
        user.setRoles(Set.of(roleUser));
        userRepository.save(user);

        return "redirect:/login";
    }
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        if (isAdmin) return "redirect:/admin/home";
        if (isManager) return "redirect:/manager/home";
        return "redirect:/user/home";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
