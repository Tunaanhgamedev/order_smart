package com.doan.quanlydonhang.service;

import com.doan.quanlydonhang.entity.Product;
import com.doan.quanlydonhang.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@SessionScope // QUAN TRỌNG: Giúp mỗi khách hàng có 1 giỏ hàng riêng, không bị lẫn lộn
public class CartService {

    @Autowired
    private ProductRepository productRepository;

    // Danh sách các món đã chọn
    private List<Product> cartItems = new ArrayList<>();

    // 1. Thêm sản phẩm vào giỏ
    public void addToCart(Long productId) {
        // Tìm xem sản phẩm có tồn tại trong kho không
        Optional<Product> product = productRepository.findById(productId);
        // Nếu có thì thêm vào danh sách
        if (product.isPresent()) {
            cartItems.add(product.get());
        }
    }

    // 2. Lấy danh sách để hiển thị ra màn hình
    public List<Product> getCartItems() {
        return cartItems;
    }

    // 3. Xóa sản phẩm khỏi giỏ
    public void removeProduct(Long productId) {
        // Xóa món đầu tiên tìm thấy có ID trùng khớp
        cartItems.removeIf(p -> p.getId().equals(productId));
    }

    // 4. Xóa sạch giỏ hàng (khi đặt hàng xong)
    public void clearCart() {
        cartItems.clear();
    }

    // 5. Tính tổng tiền
    public double getTotalAmount() {
        return cartItems.stream()
                .mapToDouble(Product::getPrice)
                .sum();
    }
    
    // 6. Đếm số lượng món đang có
    public int getCartCount() {
        return cartItems.size();
    }
}