package com.example.pract.controller;

import com.example.pract.model.*;
import com.example.pract.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserShopController {

    private final CoffeeProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final AddressRepository addressRepository;


    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "user/home";
    }


    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "user/products";
    }


    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Object attr = session.getAttribute("CART");
        if (attr == null) {
            Map<Integer, CartItem> cart = new LinkedHashMap<>();
            session.setAttribute("CART", cart);
            return cart;
        }
        return (Map<Integer, CartItem>) attr;
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session
    ) {
        CoffeeProduct product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        Map<Integer, CartItem> cart = getCart(session);

        CartItem item = cart.get(id);
        if (item == null) {
            cart.put(id, new CartItem(product, quantity));
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }

        return "redirect:/user/cart";
    }

    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        Map<Integer, CartItem> cart = getCart(session);

        BigDecimal total = cart.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("total", total);

        return "user/cart";
    }

    @PostMapping("/cart/update/{id}")
    public String updateCartItem(
            @PathVariable Integer id,
            @RequestParam int quantity,
            HttpSession session
    ) {
        Map<Integer, CartItem> cart = getCart(session);
        CartItem item = cart.get(id);
        if (item != null) {
            if (quantity <= 0) {
                cart.remove(id);
            } else {
                item.setQuantity(quantity);
            }
        }
        return "redirect:/user/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String removeCartItem(
            @PathVariable Integer id,
            HttpSession session
    ) {
        Map<Integer, CartItem> cart = getCart(session);
        cart.remove(id);
        return "redirect:/user/cart";
    }


    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session) {
        Map<Integer, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/user/cart";
        }

        BigDecimal total = cart.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("total", total);

        // простая форма адреса (строка), чтобы не усложнять
        model.addAttribute("address", "");
        return "user/checkout";
    }

    @PostMapping("/checkout")
    @Transactional
    public String processCheckout(
            @RequestParam("address") String addressText,
            Authentication auth,
            HttpSession session
    ) {
        Map<Integer, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/user/cart";
        }

        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + auth.getName()));

        Address address = new Address();
        address.setUser(user);
        address.setCity("Не указано");
        address.setStreet(addressText); // то, что ввёл пользователь
        address.setHouse("-");
        address = addressRepository.save(address);

        // 2) создаём заказ и ПРИВЯЗЫВАЕМ адрес
        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);              // <-- вот этой строки не хватало
        order.setStatus("NEW");
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalPrice(BigDecimal.ZERO);

        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;

        // 3) создаём позиции заказа
        for (CartItem ci : cart.values()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(ci.getProduct());
            item.setQuantity(ci.getQuantity());
            item.setPricePerUnit(ci.getProduct().getPrice());

            orderItemRepository.save(item);

            total = total.add(ci.getTotalPrice());
        }

        // 4) обновляем сумму заказа
        order.setTotalPrice(total);
        orderRepository.save(order);

        // 5) очищаем корзину
        session.setAttribute("CART", new LinkedHashMap<Integer, CartItem>());

        return "redirect:/user/orders";
    }



    @GetMapping("/orders")
    public String userOrders(Authentication auth, Model model) {
        String username = auth.getName();
        List<Order> orders = orderRepository
                .findByUserUsernameOrderByCreatedAtDesc(username);
        model.addAttribute("orders", orders);
        return "user/orders";
    }

    @GetMapping("/orders/{id}")
    public String userOrderDetails(
            @PathVariable Integer id,
            Authentication auth,
            Model model
    ) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));

        // защита: пользователь может смотреть только свои заказы
        if (!order.getUser().getUsername().equals(auth.getName())) {
            return "redirect:/user/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("items", order.getItems());
        return "user/order-details";
    }
}
