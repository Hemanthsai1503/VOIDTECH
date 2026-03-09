package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.service.CartItemService;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartItemService cartItemService;

    // ✅ Simulated logged-in user (same as CartController)
    private User getLoggedInUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("Test User");
        return user;
    }

    @GetMapping("/products")
    public String viewProducts(@RequestParam(required = false) String category, Model model) {
        try {
            System.out.println("🔹 [DEBUG] Loading products page. Category: " + category);
            
            List<Product> products;
            if (category != null && !category.isEmpty()) {
                products = productService.getProductsByCategory(category);
                model.addAttribute("selectedCategory", category);
                System.out.println("🔹 [DEBUG] Products by category '" + category + "': " + products.size());
            } else {
                products = productService.getAllProducts();
                System.out.println("🔹 [DEBUG] All products: " + products.size());
            }

            model.addAttribute("products", products);
            model.addAttribute("categories", productService.getAllCategories());

            // ✅ Add cart count for navbar
            int cartCount = cartItemService.getUserCartItems(getLoggedInUser()).size();
            model.addAttribute("cartCount", cartCount);
            System.out.println("🔹 [DEBUG] Cart count: " + cartCount);

            return "products";
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to load products: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Unable to load products: " + e.getMessage());
            model.addAttribute("products", List.of());
            model.addAttribute("categories", List.of());
            model.addAttribute("cartCount", 0);
            return "products";
        }
    }

    // ✅ Product Details Page with enhanced functionality
    @GetMapping("/product/{id}")
    public String viewProductDetails(@PathVariable Long id, Model model) {
        try {
            System.out.println("🔹 [DEBUG] Loading product details for ID: " + id);
            
            Optional<Product> productOpt = productService.getProductById(id);
            if (productOpt.isEmpty()) {
                System.err.println("❌ [ERROR] Product not found with ID: " + id);
                model.addAttribute("error", "Product not found");
                return "redirect:/products";
            }
            
            Product product = productOpt.get();
            System.out.println("🔹 [DEBUG] Product found: " + product.getName());

            // ✅ Dynamic sizes based on category
            List<String> sizes = getSizesForCategory(product.getCategory());
            
            // ✅ Get similar products (same category, excluding current product)
            List<Product> similarProducts = productService.getSimilarProducts(id);
            System.out.println("🔹 [DEBUG] Similar products found: " + similarProducts.size());

            model.addAttribute("product", product);
            model.addAttribute("sizes", sizes);
            model.addAttribute("similarProducts", similarProducts);

            // ✅ Add cart count and categories for navbar
            int cartCount = cartItemService.getUserCartItems(getLoggedInUser()).size();
            model.addAttribute("cartCount", cartCount);
            model.addAttribute("categories", productService.getAllCategories());

            // ✅ Add product specifications (if available)
            addProductSpecifications(product, model);

            return "product";
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to load product details: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Unable to load product details: " + e.getMessage());
            model.addAttribute("cartCount", 0);
            return "redirect:/products";
        }
    }

    // ✅ Helper method to get sizes based on category
    private List<String> getSizesForCategory(String category) {
        if (category == null) {
            return Arrays.asList("OneSize");
        }
        
        String lowerCategory = category.toLowerCase();
        
        if (lowerCategory.contains("shirt") || lowerCategory.contains("tshirt") || 
            lowerCategory.contains("top") || lowerCategory.contains("jacket")) {
            return Arrays.asList("XS", "S", "M", "L", "XL", "XXL");
        } else if (lowerCategory.contains("pant") || lowerCategory.contains("jean") || 
                   lowerCategory.contains("trouser") || lowerCategory.contains("bottom")) {
            return Arrays.asList("28", "30", "32", "34", "36", "38", "40", "42");
        } else if (lowerCategory.contains("shoe") || lowerCategory.contains("footwear")) {
            return Arrays.asList("6", "7", "8", "9", "10", "11", "12");
        } else if (lowerCategory.contains("phone") || lowerCategory.contains("mobile")) {
            return Arrays.asList("64GB", "128GB", "256GB", "512GB");
        } else {
            return Arrays.asList("OneSize");
        }
    }

    // ✅ Helper method to add product specifications
    private void addProductSpecifications(Product product, Model model) {
        try {
            // You can enhance this based on your product entity structure
            // For now, we'll create basic specs based on category
            String category = product.getCategory().toLowerCase();
            
            if (category.contains("phone") || category.contains("mobile")) {
                model.addAttribute("productType", "Electronics");
                model.addAttribute("warranty", "1 Year Manufacturer Warranty");
                model.addAttribute("returnPolicy", "7 Days Return Policy");
            } else if (category.contains("audio") || category.contains("headphone") || category.contains("speaker")) {
                model.addAttribute("productType", "Audio Equipment");
                model.addAttribute("warranty", "6 Months Warranty");
                model.addAttribute("returnPolicy", "7 Days Return Policy");
            } else if (category.contains("watch")) {
                model.addAttribute("productType", "Wearable Technology");
                model.addAttribute("warranty", "1 Year Warranty");
                model.addAttribute("returnPolicy", "14 Days Return Policy");
            } else {
                model.addAttribute("productType", "General Product");
                model.addAttribute("warranty", "Standard Warranty");
                model.addAttribute("returnPolicy", "7 Days Return Policy");
            }
            
            // Add stock status
            if (product.getStockQuantity() > 0) {
                model.addAttribute("stockStatus", "In Stock");
                model.addAttribute("stockQuantity", product.getStockQuantity());
            } else {
                model.addAttribute("stockStatus", "Out of Stock");
                model.addAttribute("stockQuantity", 0);
            }
            
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to add product specifications: " + e.getMessage());
            // Don't throw error, just continue without specs
        }
    }
}