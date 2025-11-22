package com.example.pract.repository;


import com.example.pract.model.CoffeeProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoffeeProductRepository extends JpaRepository<CoffeeProduct, Integer> {}