package com.doan.quanlydonhang.repository;

import com.doan.quanlydonhang.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List; // Nhớ import List

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // 1. Các hàm cơ bản (save, findAll...) đã có sẵn, không cần viết.

    // 2. TINH CHỈNH: Thêm hàm tìm kiếm theo tên (Tìm gần đúng - Like search)
    // Ví dụ: Nhập "Sam" sẽ ra "Samsung Galaxy..."
    List<Product> findByProductNameContainingIgnoreCase(String keyword);
}