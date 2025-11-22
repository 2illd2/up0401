package com.example.pract.controller;

import com.example.pract.model.Category;
import com.example.pract.repository.CategoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/categories-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping
    public String createCategory(
            @ModelAttribute("category") @Valid Category category,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/category-form";
        }
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
        model.addAttribute("category", category);
        return "admin/category-form";
    }

    // обновление
    @PostMapping("/{id}")
    public String updateCategory(
            @PathVariable Integer id,
            @ModelAttribute("category") @Valid Category category,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/category-form";
        }
        category.setId(id);
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Integer id) {
        categoryRepository.deleteById(id);
        return "redirect:/admin/categories";
    }
}
