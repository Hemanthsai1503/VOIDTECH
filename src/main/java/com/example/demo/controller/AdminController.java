package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;

    @Autowired
    public AdminController(ProductService productService) {
        this.productService = productService;
    }

    // ✅ Show Admin Dashboard (with all products)
    @GetMapping
    public String adminPage(HttpSession session, Model model) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login"; // Redirect to login if not authenticated
        }
        model.addAttribute("products", productService.getAllProducts());
        return "admin";
    }

    // ✅ Add New Product
    @PostMapping("/addProduct")
    public String addProduct(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam double price,
                             @RequestParam int stockQuantity,
                             @RequestParam String description,
                             @RequestParam("images") MultipartFile[] images,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login";
        }
        try {
            Product product = new Product(name, description, price, stockQuantity, category);
            productService.saveProductWithImages(product, images);
            redirectAttributes.addFlashAttribute("successMessage", "✅ Product added successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Failed to upload product images.");
            e.printStackTrace();
        }
        return "redirect:/admin";
    }

    // ✅ Load Edit Product Page
    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login";
        }
        Optional<Product> product = productService.getProductById(id);
        if (product.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Product not found.");
            return "redirect:/admin";
        }
        model.addAttribute("product", product.get());
        return "edit-product";
    }

    // ✅ Update Product & Add New Images
    @PostMapping("/edit/{id}")
    public String updateProduct(@PathVariable Long id,
                                @RequestParam String name,
                                @RequestParam String category,
                                @RequestParam double price,
                                @RequestParam int stockQuantity,
                                @RequestParam String description,
                                @RequestParam(value = "newImages", required = false) MultipartFile[] newImages,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login";
        }
        try {
            productService.updateProductWithImages(id, name, description, price, stockQuantity, category, newImages);
            redirectAttributes.addFlashAttribute("successMessage", "✅ Product updated successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Failed to update product images.");
            e.printStackTrace();
        }
        return "redirect:/admin";
    }

    // ✅ Delete Product
    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login";
        }
        productService.deleteProductAndImages(id);
        redirectAttributes.addFlashAttribute("successMessage", "✅ Product deleted successfully!");
        return "redirect:/admin";
    }

    // ✅ Delete Single Image & Redirect Back to Edit Page
    @GetMapping("/delete-image/{imageId}")
    public String deleteProductImage(@PathVariable Long imageId,
                                     @RequestParam(required = false) Long redirectProductId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminUser") == null) {
            return "redirect:/login";
        }
        productService.deleteImageById(imageId);
        redirectAttributes.addFlashAttribute("successMessage", "✅ Image deleted successfully!");
        if (redirectProductId != null) {
            return "redirect:/admin/edit/" + redirectProductId;
        } else {
            return "redirect:/admin";
        }
    }
}