package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.entity.CartItem;
import com.example.demo.service.CartItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.List;

@ControllerAdvice
public class GlobalCountAdvice {
    
    @Autowired
    private CartItemService cartItemService;

    // ✅ Temporary simulated user (replace later with session-based user)
    private User getLoggedInUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("Test User");
        return user;
    }

    // ✅ Expose cart count globally with error handling
    @ModelAttribute("cartCount")
    public int getCartCount() {
        try {
            int count = cartItemService.getUserCartItems(getLoggedInUser()).size();
            System.out.println("🔹 [DEBUG] Global cart count: " + count);
            return count;
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to get global cart count: " + e.getMessage());
            return 0;
        }
    }
   
    // ✅ Expose full cart items globally for dropdown with error handling
    @ModelAttribute("cartItems")
    public List<CartItem> getCartItems() {
        try {
            List<CartItem> items = cartItemService.getUserCartItems(getLoggedInUser());
            System.out.println("🔹 [DEBUG] Global cart items: " + items.size());
            return items;
        } catch (Exception e) {
            System.err.println("❌ [ERROR] Failed to get global cart items: " + e.getMessage());
            return List.of(); // Return empty list on error
        }
    }
}