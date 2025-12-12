package com.doan.quanlydonhang.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "order_details")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Double price;
    private int quantity;

    public OrderDetail() {}

    public OrderDetail(Order order, Product product, Double price, int quantity) {
        this.order = order;
        this.product = product;
        this.price = price;
        this.quantity = quantity;
    }
    
    // Getters & Setters
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Double getPrice() { return price; }
    public int getQuantity() { return quantity; }
}