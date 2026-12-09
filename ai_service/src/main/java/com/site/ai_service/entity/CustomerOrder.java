package com.site.ai_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// One row of the dataset (customer_orders.csv) -> MySQL table "customer_orders" in ai_db
@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    // order id comes from the dataset (order_id column), so it is not generated
    @Id
    private Long id;

    private Long customerId;

    private String customerName;

    private String productName;

    private int quantity;

    // unit price in ETB
    private double price;

    private LocalDate orderDate;

    public CustomerOrder() {
    }

    public CustomerOrder(Long id, Long customerId, String customerName, String productName,
                         int quantity, double price, LocalDate orderDate) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.orderDate = orderDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }
}
