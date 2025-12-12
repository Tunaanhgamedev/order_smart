
package com.doan.quanlydonhang.repository;

import com.doan.quanlydonhang.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Lưu ý: o.status = 'DONE' (phải có dấu nháy đơn bao quanh chữ DONE)
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'DONE'")
    Double sumTotalRevenue();
}