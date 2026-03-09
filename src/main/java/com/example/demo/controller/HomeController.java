package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        System.out.println("🔹 [DEBUG] Loading Home Page...");

        try {
            List<Product> products = productService.getAllProducts();
            System.out.println("🔹 [DEBUG] Products fetched: " + (products != null ? products.size() : "NULL"));

            model.addAttribute("products", products);
        } catch (Exception e) {
            System.err.println("❌ [ERROR] While fetching products: " + e.getMessage());
            e.printStackTrace();
        }

        return "home"; 
    }
}