package com.example.pract.controller;

import com.example.pract.model.Order;
import com.example.pract.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/orders")
public class ManagerOrderController {

    private final OrderRepository orderRepository;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "manager/orders-list";
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Integer id, Model model) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        model.addAttribute("order", order);
        model.addAttribute("items", order.getItems()); // если есть getItems()
        return "manager/order-details";
    }
    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Integer id,
            @RequestParam("status") String status
    ) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));

        order.setStatus(status); // NEW, IN_PROGRESS, DONE, CANCELLED
        orderRepository.save(order);

        return "redirect:/manager/orders/" + id;
    }
}
