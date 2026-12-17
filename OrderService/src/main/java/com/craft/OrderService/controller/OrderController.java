package com.craft.OrderService.controller;

import com.craft.OrderService.entity.Orders;
import com.craft.OrderService.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET http://localhost:8081/api/orders/allorders
    @GetMapping("/allorders")
    public List<Orders> getAllOrders() {
        return orderService.getAllOrders();
    }

    // GET http://localhost:8081/api/orders/customer/{customerId}
    @GetMapping("/customer/{customerId}")
    public List<Orders> getOrdersByCustomerId(@PathVariable String customerId) {
        return orderService.getOrdersByCustomerId(customerId);
    }

    // POST http://localhost:8081/api/orders
    @PostMapping
    public Orders createOrder(@RequestBody Orders orders) {
        return orderService.saveOrder(orders);
    }

    // PUT http://localhost:8081/api/orders/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Orders> updateOrder(@PathVariable String id, @RequestBody Orders order) {
        order.setId(id);
        Orders updatedOrder = orderService.saveOrder(order);
        return ResponseEntity.ok(updatedOrder);
    }

    // DELETE http://localhost:8081/api/orders/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
