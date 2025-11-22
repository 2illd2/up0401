package com.example.pract.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/manager")
public class ManagerHomeController {

    @GetMapping("/home")
    public String managerHome() {
        return "manager/home";
    }
}
