package com.doan.quanlydonhang.repository;

import com.doan.quanlydonhang.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    
    // Interface hứng kết quả (Chỉ cần Tên và Số lượng)
    public interface ProductStats {
        String getProductName(); 
        Long getTotalSold();     
    }

    // SỬA LẠI: 
    // 1. Dùng SUM(d.quantity) để cộng dồn số lượng (Ví dụ 1 đơn mua 2 cái thì tính là 2)
    // 2. Thêm WHERE d.order.status = 'DONE' (Chỉ tính đơn đã thu tiền thành công)
    @Query("SELECT d.product.productName as productName, " +
           "SUM(d.quantity) as totalSold " +
           "FROM OrderDetail d " +
           "WHERE d.order.status = 'DONE' " + 
           "GROUP BY d.product.productName " +
           "ORDER BY totalSold DESC")
    List<ProductStats> getProductStatistics();
}