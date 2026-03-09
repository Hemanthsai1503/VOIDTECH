package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutController {

    @GetMapping("/about")
    public String about(Model model) {
        System.out.println("🔹 [DEBUG] Loading About Page...");
        
        // You can add data to the model for the about page here, if needed.
        // For example: model.addAttribute("companyName", "VOID TECH");

        return "about"; // ✅ Ensure file is 'about.html' (lowercase)
    }
}