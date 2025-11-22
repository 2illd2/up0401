package com.example.pract.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(optional = false)
    @JoinColumn(name = "coffee_product_id")
    private CoffeeProduct product;

    @Min(1)
    @Column(nullable = false)
    private Integer quantity;

    @Min(0)
    @Column(nullable = false)
    private BigDecimal pricePerUnit;
}
