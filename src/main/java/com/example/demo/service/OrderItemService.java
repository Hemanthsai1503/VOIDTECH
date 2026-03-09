package com.example.demo.service;

import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Order;
import com.example.demo.repository.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderItemService {

    @Autowired
    private OrderItemRepository orderItemRepository;

    // ✅ Save single order item
    public OrderItem saveOrderItem(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }

    // ✅ Save multiple order items
    public List<OrderItem> saveAllOrderItems(List<OrderItem> orderItems) {
        return orderItemRepository.saveAll(orderItems);
    }

    // ✅ Get order item by ID
    public Optional<OrderItem> getOrderItemById(Long orderItemId) {
        return orderItemRepository.findById(orderItemId);
    }

    // ✅ Get all order items for a given order
    public List<OrderItem> getOrderItemsByOrder(Order order) {
        return orderItemRepository.findByOrder(order);
    }

    // ✅ Update order item quantity
    public OrderItem updateQuantity(Long orderItemId, int quantity) {
        Optional<OrderItem> orderItemOpt = orderItemRepository.findById(orderItemId);
        if (orderItemOpt.isPresent()) {
            OrderItem orderItem = orderItemOpt.get();
            orderItem.setQuantity(quantity);
            return orderItemRepository.save(orderItem);
        }
        throw new RuntimeException("OrderItem not found with ID: " + orderItemId);
    }

    // ✅ Delete order item by ID
    public void deleteOrderItem(Long orderItemId) {
        if (orderItemRepository.existsById(orderItemId)) {
            orderItemRepository.deleteById(orderItemId);
        } else {
            throw new RuntimeException("OrderItem not found with ID: " + orderItemId);
        }
    }

    // ✅ Delete all items for a given order
    public void deleteOrderItemsByOrder(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        orderItemRepository.deleteAll(items);
    }

    // ✅ Check if an order item exists
    public boolean existsById(Long orderItemId) {
        return orderItemRepository.existsById(orderItemId);
    }
}