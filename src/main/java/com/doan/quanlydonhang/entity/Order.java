package com.doan.quanlydonhang.entity;

import jakarta.persistence.*;
import java.util.Date;
@Entity
@Table(name = "orders") // Map với bảng orders vừa tạo trong SQL
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name")
    private String customerName; // Tên khách

    @Column(name = "total_amount")
    private Double totalAmount; // Tổng tiền

    @Column(name = "status")
    private String status; // Trạng thái: PENDING, PROCESSING, DONE

    @Column(name = "order_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date orderDate; // Ngày giờ đặt

    // --- Constructor ---
    public Order() {}

    public Order(String customerName, Double totalAmount, String status) {
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = new Date(); // Lấy giờ hiện tại
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }
}