package com.example.pract.controller;

import com.example.pract.model.CoffeeProduct;
import com.example.pract.model.Category;
import com.example.pract.repository.CoffeeProductRepository;
import com.example.pract.repository.CategoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class CoffeeProductController {

    private final CoffeeProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    // Список всех товаров
    @GetMapping
    public String listProducts(Model model) {
        List<CoffeeProduct> products = productRepo.findAll();
        model.addAttribute("products", products);
        return "products/list"; // templates/products/list.html
    }

    // Форма создания
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new CoffeeProduct());
        model.addAttribute("categories", categoryRepo.findAll());
        return "products/form"; // один и тот же шаблон для create/edit
    }

    // Создание
    @PostMapping
    public String createProduct(
            @ModelAttribute("product") @Valid CoffeeProduct product,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            return "products/form";
        }
        productRepo.save(product);
        return "redirect:/admin/products";
    }

    // Форма редактирования
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        CoffeeProduct product = productRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepo.findAll());
        return "products/form";
    }

    // Обновление
    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Integer id,
            @ModelAttribute("product") @Valid CoffeeProduct product,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            return "products/form";
        }
        product.setId(id);
        productRepo.save(product);
        return "redirect:/admin/products";
    }

    // Удаление
    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Integer id) {
        productRepo.deleteById(id);
        return "redirect:/admin/products";
    }
}
