package com.example.demo.controller;

import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.service.CartItemService;
import com.example.demo.service.ProductService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartItemService cartItemService;

    @Autowired
    private ProductService productService;

    // ✅ Simulated logged-in user
    private User getLoggedInUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("Test User"); // Added name field
        return user;
    }

    // ✅ View full cart page with error handling
    @GetMapping
    public String viewCart(Model model) {
        try {
            List<CartItem> cartItems = cartItemService.getUserCartItems(getLoggedInUser());
            double totalAmount = cartItems.stream()
                    .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                    .sum();

            model.addAttribute("cartItems", cartItems);
            model.addAttribute("totalAmount", totalAmount);
            model.addAttribute("cartItemCount", cartItems.size());
            
            return "cart"; // Will render cart.html
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Unable to load cart: " + e.getMessage());
            model.addAttribute("cartItems", List.of()); // Empty list
            model.addAttribute("totalAmount", 0.0);
            model.addAttribute("cartItemCount", 0);
            return "cart";
        }
    }

    // ✅ Add product to cart with better error handling and logging
    @PostMapping("/add/{productId}")
    @ResponseBody
    public String addProductToCart(@PathVariable Long productId) {
        try {
            System.out.println("🔹 [DEBUG] Adding product to cart. Product ID: " + productId);
            
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));
            
            System.out.println("🔹 [DEBUG] Product found: " + product.getName());
            
            User user = getLoggedInUser();
            System.out.println("🔹 [DEBUG] User: " + user.getEmail());
            
            cartItemService.addToCart(user, product, 1);
            System.out.println("✅ [SUCCESS] Product added to cart successfully");
            
            return "success";
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to add product to cart: " + e.getMessage());
            e.printStackTrace();
            return "error: " + e.getMessage();
        }
    }

    // ✅ Get cart item count with better error handling
    @GetMapping("/count")
    @ResponseBody
    public int getCartCount() {
        try {
            int count = cartItemService.getUserCartItems(getLoggedInUser()).size();
            System.out.println("🔹 [DEBUG] Cart count: " + count);
            return count;
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to get cart count: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    // ✅ Increase quantity with error handling
    @GetMapping("/increase/{cartItemId}")
    public String increaseQuantity(@PathVariable Long cartItemId, 
                                   HttpServletRequest request, 
                                   RedirectAttributes redirectAttributes) {
        try {
            System.out.println("🔹 [DEBUG] Increasing quantity for cart item: " + cartItemId);
            cartItemService.increaseQuantity(cartItemId);
            redirectAttributes.addFlashAttribute("message", "Quantity updated successfully");
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to increase quantity: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to update quantity: " + e.getMessage());
        }
        return "redirect:" + getRefererOrDefault(request);
    }

    // ✅ Decrease quantity with error handling
    @GetMapping("/decrease/{cartItemId}")
    public String decreaseQuantity(@PathVariable Long cartItemId, 
                                   HttpServletRequest request, 
                                   RedirectAttributes redirectAttributes) {
        try {
            System.out.println("🔹 [DEBUG] Decreasing quantity for cart item: " + cartItemId);
            cartItemService.decreaseQuantity(cartItemId);
            redirectAttributes.addFlashAttribute("message", "Quantity updated successfully");
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to decrease quantity: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to update quantity: " + e.getMessage());
        }
        return "redirect:" + getRefererOrDefault(request);
    }

    // ✅ Remove item from cart with error handling
    @GetMapping("/remove/{cartItemId}")
    public String removeCartItem(@PathVariable Long cartItemId, 
                                 HttpServletRequest request, 
                                 RedirectAttributes redirectAttributes) {
        try {
            System.out.println("🔹 [DEBUG] Removing cart item: " + cartItemId);
            cartItemService.removeCartItem(cartItemId);
            redirectAttributes.addFlashAttribute("message", "Item removed from cart");
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to remove item: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to remove item: " + e.getMessage());
        }
        return "redirect:" + getRefererOrDefault(request);
    }

    // ✅ Helper method for safe referer fallback
    private String getRefererOrDefault(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        return (referer != null && !referer.isEmpty()) ? referer : "/cart";
    }

    // ✅ Error handler for this controller
    @ExceptionHandler(Exception.class)
    public String handleError(Exception e, Model model) {
        System.err.println("❌ [ERROR] Global cart error handler: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", "An error occurred: " + e.getMessage());
        model.addAttribute("cartItems", List.of());
        model.addAttribute("totalAmount", 0.0);
        model.addAttribute("cartItemCount", 0);
        return "cart";
    }
}