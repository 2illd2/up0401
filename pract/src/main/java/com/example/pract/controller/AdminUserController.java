package com.example.pract.controller;

import com.example.pract.model.Role;
import com.example.pract.model.User;
import com.example.pract.repository.RoleRepository;
import com.example.pract.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users-list";
    }

    @GetMapping("/{id}/edit")
    public String editUserRoles(@PathVariable Integer id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        List<Role> allRoles = roleRepository.findAll();

        model.addAttribute("user", user);
        model.addAttribute("allRoles", allRoles);
        return "admin/user-edit";
    }

    // сохранение ролей
    @PostMapping("/{id}/roles")
    public String updateUserRoles(
            @PathVariable Integer id,
            @RequestParam(value = "roleIds", required = false) List<Integer> roleIds
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        Set<Role> newRoles = new HashSet<>();
        if (roleIds != null) {
            for (Integer roleId : roleIds) {
                Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));
                newRoles.add(role);
            }
        }
        user.setRoles(newRoles);
        userRepository.save(user);

        return "redirect:/admin/users";
    }

    // удаление пользователя
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Integer id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }
}
