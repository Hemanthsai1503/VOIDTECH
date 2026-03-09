package com.example.demo.controller;

import com.example.demo.entity.*;
import com.example.demo.service.*;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private CartItemService cartItemService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderItemService orderItemService;
    
    @Value("${razorpay.key.id:rzp_test_R59eJuRXCLElEW}")
    private String razorpayKeyId;
    
    @Value("${razorpay.key.secret:8Bfi2vk2S10LYB1I6tNtHUwM}")
    private String razorpayKeySecret;

    // ✅ Simulated logged-in user
    private User getLoggedInUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("Test User");
        user.setMobileNumber("+91 9876543210");
        return user;
    }

    // ✅ Show checkout page
    @GetMapping
    public String showCheckoutPage(Model model) {
        try {
            User user = getLoggedInUser();
            List<CartItem> cartItems = cartItemService.getUserCartItems(user);
            
            if (cartItems.isEmpty()) {
                model.addAttribute("error", "Your cart is empty. Add some products to checkout.");
                return "redirect:/cart";
            }
            
            double totalAmount = cartItems.stream()
                    .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                    .sum();
            
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("totalAmount", totalAmount);
            model.addAttribute("user", user);
            model.addAttribute("razorpayKeyId", razorpayKeyId);
            
            return "checkout"; // Will render checkout.html
            
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Unable to load checkout page: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    // ✅ Create Razorpay Order
    @PostMapping("/create-razorpay-order")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createRazorpayOrder(@RequestBody Map<String, Object> orderRequest) {
        try {
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            
            JSONObject orderParams = new JSONObject();
            orderParams.put("amount", Math.round(Double.parseDouble(orderRequest.get("amount").toString()) * 100)); // Amount in paise
            orderParams.put("currency", "INR");
            orderParams.put("receipt", "order_rcptid_" + System.currentTimeMillis());
            
            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderParams);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", razorpayOrder.get("id"));
            response.put("amount", razorpayOrder.get("amount"));
            response.put("currency", razorpayOrder.get("currency"));
            response.put("status", razorpayOrder.get("status"));
            
            return ResponseEntity.ok(response);
            
        } catch (RazorpayException e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to create Razorpay order: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // ✅ Process order and save to database
    @PostMapping("/place-order")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody OrderRequest orderRequest) {
        try {
            User user = getLoggedInUser();
            List<CartItem> cartItems = cartItemService.getUserCartItems(user);
            
            if (cartItems.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Cart is empty");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // ✅ Create new Order
            Order order = new Order();
            order.setUser(user);
            order.setOrderDate(LocalDateTime.now());
            order.setTotalAmount(orderRequest.getTotalAmount());
            order.setStatus(orderRequest.getStatus());
            
            // ✅ Build delivery address
            String fullAddress = String.join(", ", 
                orderRequest.getAddress(),
                orderRequest.getCity(),
                orderRequest.getState(),
                orderRequest.getPincode(),
                orderRequest.getCountry()
            );
            order.setDeliveryAddress(fullAddress);
            order.setDeliveryInstructions(orderRequest.getDeliveryInstructions());
            
            // ✅ Set estimated delivery (7 days from now)
            order.setEstimatedDelivery(LocalDate.now().plusDays(7));
            
            // ✅ Generate tracking number
            order.setTrackingNumber("RAVE" + System.currentTimeMillis());
            
            // ✅ Save order first
            Order savedOrder = orderService.saveOrder(order);
            
            // ✅ Create order items from cart items
            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(savedOrder);
                orderItem.setProduct(cartItem.getProduct());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPriceAtPurchase(cartItem.getProduct().getPrice());
                orderItem.setSize(cartItem.getProduct().getSizes()); // You might want to track specific size chosen
                orderItem.setDiscount(0.0);
                orderItem.setSubtotal(cartItem.getProduct().getPrice() * cartItem.getQuantity());
                
                orderItems.add(orderItem);
            }
            
            // ✅ Save all order items
            orderItemService.saveAllOrderItems(orderItems);
            
            // ✅ Clear cart after successful order
            cartItemService.clearUserCart(user);
            
            // ✅ If payment was successful via Razorpay, verify it
            if ("razorpay".equals(orderRequest.getPaymentMethod()) && 
                orderRequest.getPaymentId() != null) {
                
                boolean paymentVerified = verifyRazorpayPayment(
                    orderRequest.getOrderId(), 
                    orderRequest.getPaymentId(), 
                    orderRequest.getSignature()
                );
                
                if (paymentVerified) {
                    savedOrder.setStatus("PAID");
                } else {
                    savedOrder.setStatus("PAYMENT_FAILED");
                }
                orderService.saveOrder(savedOrder);
            }
            
            // ✅ Return success response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orderId", savedOrder.getId());
            response.put("trackingNumber", savedOrder.getTrackingNumber());
            response.put("message", "Order placed successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to process order: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // ✅ Verify Razorpay Payment
    private boolean verifyRazorpayPayment(String orderId, String paymentId, String signature) {
        try {
            String generatedSignature = hmacSha256(orderId + "|" + paymentId, razorpayKeySecret);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ HMAC SHA256 for signature verification
    private String hmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] digest = mac.doFinal(data.getBytes());
        return bytesToHex(digest);
    }
    
    // ✅ Convert bytes to hex string
    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    // ✅ Order Success Page
    @GetMapping("/success")
    public String orderSuccess(@RequestParam("orderId") Long orderId, Model model) {
        try {
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                List<OrderItem> orderItems = orderItemService.getOrderItemsByOrder(order);
                model.addAttribute("order", order);
                model.addAttribute("orderItems", orderItems);
                return "order-success";
            } else {
                model.addAttribute("error", "Order not found");
                return "redirect:/home";
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Unable to load order details");
            return "redirect:/home";
        }
    }

    // ✅ Order Request DTO
    public static class OrderRequest {
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private String city;
        private String pincode;
        private String state;
        private String country;
        private String deliveryInstructions;
        private String paymentMethod;
        private double totalAmount;
        private String status;
        private String paymentId;
        private String orderId;
        private String signature;

        // ✅ Getters and Setters
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public String getDeliveryInstructions() { return deliveryInstructions; }
        public void setDeliveryInstructions(String deliveryInstructions) { this.deliveryInstructions = deliveryInstructions; }

        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getPaymentId() { return paymentId; }
        public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }

        public String getSignature() { return signature; }
        public void setSignature(String signature) { this.signature = signature; }
    }
}