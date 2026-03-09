package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * ✅ Place an order from the user's cart
     * @param user The user placing the order
     * @param deliveryAddress Delivery address provided at checkout
     * @param deliveryInstructions Optional delivery notes
     * @return The created Order
     */
    public Order placeOrder(User user, String deliveryAddress, String deliveryInstructions) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot place order: cart is empty.");
        }

        // ✅ Create new order
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");

        // ✅ Delivery Details
        order.setDeliveryAddress(deliveryAddress);
        order.setDeliveryInstructions(deliveryInstructions);
        order.setTrackingNumber("TRK-" + UUID.randomUUID().toString().substring(0, 8)); // auto-generate tracking number
        order.setEstimatedDelivery(LocalDate.now().plusDays(5)); // default estimated delivery is 5 days later

        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        // ✅ Convert cart items into order items
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();
            double price = product.getPrice();

            // ✅ Create OrderItem using new constructor
            OrderItem orderItem = new OrderItem(order, product, quantity, price);

            // Optionally, you can set size/discount here (extend CartItem to include size/discount if needed)
            orderItem.setSize(null);        // No size provided yet
            orderItem.setDiscount(0.0);     // No discount applied initially

            // Subtotal is auto-calculated inside OrderItem
            totalAmount += orderItem.getSubtotal();
            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        // ✅ Save order and items
        Order savedOrder = orderRepository.save(order);
        orderItemRepository.saveAll(orderItems);

        // ✅ Clear user's cart
        cartItemRepository.deleteAll(cartItems);

        return savedOrder;
    }

    /**
     * ✅ Get all orders for a specific user
     */
    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUser(user);
    }

    /**
     * ✅ Get order by its ID
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * ✅ Update order status (e.g., from PENDING → SHIPPED → DELIVERED)
     */
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(status);

        if (status.equalsIgnoreCase("DELIVERED")) {
            order.setDeliveredAt(LocalDateTime.now());
        }

        return orderRepository.save(order);
    }

    /**
     * ✅ Assign tracking number manually (if required)
     */
    public Order assignTrackingNumber(Long orderId, String trackingNumber) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setTrackingNumber(trackingNumber);
        return orderRepository.save(order);
    }
    
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}