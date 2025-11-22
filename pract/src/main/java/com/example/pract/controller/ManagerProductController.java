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

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/products")
public class ManagerProductController {

    private final CoffeeProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // список товаров

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "manager/products-list";
    }
    // форма создания
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new CoffeeProduct());
        model.addAttribute("categories", categoryRepository.findAll());
        return "manager/product-form";
    }

    // создание
    @PostMapping
    public String createProduct(
            @ModelAttribute("product") @Valid CoffeeProduct product,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "manager/product-form";
        }
        productRepository.save(product);
        return "redirect:/manager/products";
    }

    // форма редактирования
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        CoffeeProduct product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        return "manager/product-form";
    }

    // обновление
    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Integer id,
            @ModelAttribute("product") @Valid CoffeeProduct product,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "manager/product-form";
        }
        product.setId(id);
        productRepository.save(product);
        return "redirect:/manager/products";
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Integer id) {
        productRepository.deleteById(id);
        return "redirect:/manager/products";
    }
}
