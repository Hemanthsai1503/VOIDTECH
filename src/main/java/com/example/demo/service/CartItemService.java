package com.example.demo.service;

import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CartItemService {

    @Autowired
    private CartItemRepository cartItemRepository;

    /**
     * ✅ Add a product to user's cart
     * If product already exists in cart, increase quantity
     */
    public CartItem addToCart(User user, Product product, int quantity) {
        // Check if product already exists in user's cart
        Optional<CartItem> existingCartItem = cartItemRepository.findByUserAndProduct(user, product);
        
        if (existingCartItem.isPresent()) {
            // Product already in cart, update quantity
            CartItem cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            return cartItemRepository.save(cartItem);
        } else {
            // Create new cart item
            CartItem newCartItem = new CartItem();
            newCartItem.setUser(user);
            newCartItem.setProduct(product);
            newCartItem.setQuantity(quantity);
            return cartItemRepository.save(newCartItem);
        }
    }

    /**
     * ✅ Get all cart items for a specific user
     */
    public List<CartItem> getUserCartItems(User user) {
        return cartItemRepository.findByUser(user);
    }

    /**
     * ✅ Get cart item by ID
     */
    public Optional<CartItem> getCartItemById(Long cartItemId) {
        return cartItemRepository.findById(cartItemId);
    }

    /**
     * ✅ Increase quantity of a cart item
     */
    public CartItem increaseQuantity(Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        cartItem.setQuantity(cartItem.getQuantity() + 1);
        return cartItemRepository.save(cartItem);
    }

    /**
     * ✅ Decrease quantity of a cart item
     * If quantity becomes 0 or less, remove the item
     */
    public CartItem decreaseQuantity(Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (cartItem.getQuantity() > 1) {
            cartItem.setQuantity(cartItem.getQuantity() - 1);
            return cartItemRepository.save(cartItem);
        } else {
            // Remove item if quantity becomes 0
            cartItemRepository.delete(cartItem);
            return null; // Item was removed
        }
    }

    /**
     * ✅ Update cart item quantity directly
     */
    public CartItem updateQuantity(Long cartItemId, int quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null; // Item was removed
        } else {
            cartItem.setQuantity(quantity);
            return cartItemRepository.save(cartItem);
        }
    }

    /**
     * ✅ Remove a specific cart item
     */
    public void removeCartItem(Long cartItemId) {
        if (cartItemRepository.existsById(cartItemId)) {
            cartItemRepository.deleteById(cartItemId);
        } else {
            throw new RuntimeException("Cart item not found");
        }
    }

    /**
     * ✅ Remove a product from user's cart
     */
    public void removeProductFromCart(User user, Product product) {
        Optional<CartItem> cartItem = cartItemRepository.findByUserAndProduct(user, product);
        cartItem.ifPresent(cartItemRepository::delete);
    }

    /**
     * ✅ Clear all items from user's cart
     */
    public void clearUserCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);
    }

    /**
     * ✅ Get total number of items in user's cart
     */
    public int getCartItemCount(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }

    /**
     * ✅ Get total price of all items in user's cart
     */
    public double getCartTotalAmount(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        return cartItems.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
    }

    /**
     * ✅ Check if a product exists in user's cart
     */
    public boolean isProductInCart(User user, Product product) {
        return cartItemRepository.findByUserAndProduct(user, product).isPresent();
    }

    /**
     * ✅ Check if user's cart is empty
     */
    public boolean isCartEmpty(User user) {
        return cartItemRepository.findByUser(user).isEmpty();
    }

    /**
     * ✅ Get cart item count for a specific product in user's cart
     */
    public int getProductQuantityInCart(User user, Product product) {
        Optional<CartItem> cartItem = cartItemRepository.findByUserAndProduct(user, product);
        return cartItem.map(CartItem::getQuantity).orElse(0);
    }

    /**
     * ✅ Merge carts (useful for guest to user cart merge)
     */
    public void mergeCarts(User fromUser, User toUser) {
        List<CartItem> fromCartItems = cartItemRepository.findByUser(fromUser);
        
        for (CartItem fromItem : fromCartItems) {
            addToCart(toUser, fromItem.getProduct(), fromItem.getQuantity());
        }
        
        // Clear the source cart
        clearUserCart(fromUser);
    }

    /**
     * ✅ Validate cart before checkout
     */
    public boolean validateCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        
        // Check if cart is empty
        if (cartItems.isEmpty()) {
            return false;
        }
        
        // Check if all products are still available and have valid quantities
        for (CartItem item : cartItems) {
            if (item.getProduct() == null || item.getQuantity() <= 0) {
                return false;
            }
            
            // You can add more validation here like:
            // - Check if product is still in stock
            // - Check if product is still active
            // - Check minimum/maximum order quantities
        }
        
        return true;
    }

    /**
     * ✅ Save a cart item (generic save method)
     */
    public CartItem saveCartItem(CartItem cartItem) {
        return cartItemRepository.save(cartItem);
    }

    /**
     * ✅ Delete all cart items (admin function)
     */
    public void deleteAllCartItems() {
        cartItemRepository.deleteAll();
    }

    /**
     * ✅ Get all cart items (admin function)
     */
    public List<CartItem> getAllCartItems() {
        return cartItemRepository.findAll();
    }

    /**
     * ✅ Check if cart item exists by ID
     */
    public boolean existsById(Long cartItemId) {
        return cartItemRepository.existsById(cartItemId);
    }
}