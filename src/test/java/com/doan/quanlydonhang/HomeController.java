package com.doan.quanlydonhang;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/") // Khi người dùng vào trang chủ (http://localhost:8080)
    public String trangChu(Model model) {
        // Gửi một dòng chữ xuống giao diện để test
        model.addAttribute("loichao", "Xin chào! Đây là trang quản lý đơn hàng.");
        
        return "index"; // Trả về file giao diện tên là index.html
    
    }
    
}
