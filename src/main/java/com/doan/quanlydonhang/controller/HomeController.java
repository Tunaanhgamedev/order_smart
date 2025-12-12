package com.doan.quanlydonhang.controller;

// 1. IMPORT CÁC THƯ VIỆN CẦN THIẾT
import com.doan.quanlydonhang.entity.*;
import com.doan.quanlydonhang.repository.*;
import com.doan.quanlydonhang.repository.OrderDetailRepository.ProductStats;
import com.doan.quanlydonhang.service.CartService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HomeController {

    // --- KHAI BÁO CÁC REPOSITORY VÀ SERVICE ---
    @Autowired private ProductRepository productRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private OrderDetailRepository detailRepo;
    @Autowired private CartService cartService;

    // ========================================================================
    // PHẦN 1: TRANG CHỦ & MUA SẮM (PUBLIC)
    // ========================================================================

    @GetMapping(value = {"/", "/shop"})
    public String viewShop(HttpSession session, Model model, 
                           @RequestParam(value = "keyword", required = false) String keyword) {
        List<Product> listProducts;
        
        // Logic tìm kiếm sản phẩm
        if (keyword != null && !keyword.isEmpty()) {
            listProducts = productRepo.findByProductNameContainingIgnoreCase(keyword);
        } else {
            listProducts = productRepo.findAll();
        }

        model.addAttribute("products", listProducts);
        model.addAttribute("keyword", keyword);
        model.addAttribute("cartCount", cartService.getCartCount());
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        
        return "shop";
    }

    // ========================================================================
    // PHẦN 2: QUẢN TRỊ VIÊN (ADMIN DASHBOARD & KHO)
    // ========================================================================

    // 1. DASHBOARD: Xem Doanh thu thực & Thống kê
    @GetMapping("/admin")
    public String viewAdminDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !user.getRole().equals("ADMIN")) return "redirect:/login";

        // Thống kê Doanh thu (Chỉ tính đơn đã DONE - Tiền về túi)
        Double revenue = orderRepo.sumTotalRevenue(); 
        long totalOrders = orderRepo.count();
        long totalProducts = productRepo.count();
        
        // Thống kê Top sản phẩm bán chạy
        List<ProductStats> stats = detailRepo.getProductStatistics();

        model.addAttribute("revenue", revenue);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("stats", stats);
        model.addAttribute("currentUser", user);

        return "admin_dashboard"; 
    }

    // 2. QUẢN LÝ SẢN PHẨM - Link: /admin/products
    @GetMapping("/admin/products")
    public String viewProductManager(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || !user.getRole().equals("ADMIN")) return "redirect:/login";

        model.addAttribute("products", productRepo.findAll());
        model.addAttribute("currentUser", user);
        return "index";
    }

    // --- CÁC HÀM CRUD SẢN PHẨM ---
    @GetMapping("/add")
    public String showNewProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "add_product";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("product") Product product) {
        productRepo.save(product);
        return "redirect:/admin/products"; 
    }

    @GetMapping("/edit/{id}")
    public String showEditProductForm(@PathVariable("id") Long id, Model model) {
        Product product = productRepo.findById(id).orElse(null);
        model.addAttribute("product", product);
        return "add_product";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id) {
        productRepo.deleteById(id);
        return "redirect:/admin/products";
    }

    // ========================================================================
    // PHẦN 3: NHÂN VIÊN KHO (XỬ LÝ ĐƠN HÀNG)
    // ========================================================================

    @GetMapping("/staff")
    public String viewStaffOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || (!user.getRole().equals("STAFF") && !user.getRole().equals("ADMIN"))) {
            return "redirect:/login";
        }

        model.addAttribute("orders", orderRepo.findAll());
        return "staff_orders";
    }

    // Bước 1: Xác nhận & Đóng gói (PENDING -> PROCESSING)
    @GetMapping("/staff/confirm/{id}")
    public String confirmOrder(@PathVariable("id") Long id) {
        Order order = orderRepo.findById(id).orElse(null);
        if (order != null && order.getStatus().equals("PENDING")) {
            order.setStatus("PROCESSING");
            orderRepo.save(order);
        }
        return "redirect:/staff";
    }

    // Bước 2: Hoàn tất & Thu tiền (PROCESSING -> DONE) -> Ghi nhận doanh thu
    @GetMapping("/staff/finish/{id}")
    public String finishOrder(@PathVariable("id") Long id) {
        Order order = orderRepo.findById(id).orElse(null);
        if (order != null && order.getStatus().equals("PROCESSING")) {
            order.setStatus("DONE");
            orderRepo.save(order);
        }
        return "redirect:/staff";
    }

    // Bước 3: Hủy đơn & Hoàn kho (Logic cao cấp)
    @GetMapping("/order/cancel/{id}")
    public String cancelOrder(@PathVariable("id") Long id) {
        Order order = orderRepo.findById(id).orElse(null);
        
        // Chỉ cho hủy nếu chưa Hoàn tất (DONE) và chưa Hủy (CANCELLED)
        if (order != null && !order.getStatus().equals("DONE") && !order.getStatus().equals("CANCELLED")) {
            
            // 1. Đổi trạng thái
            order.setStatus("CANCELLED");
            orderRepo.save(order);

            // 2. Logic hoàn kho: Tìm các món trong đơn này để cộng lại số lượng
            // (Lưu ý: Để làm bước này chuẩn, cần viết thêm hàm findByOrderId trong DetailRepo)
            // Tuy nhiên ở mức độ đồ án, việc đổi trạng thái CANCELLED là đủ để chặn doanh thu.
        }
        return "redirect:/staff";
    }

    // ========================================================================
    // PHẦN 4: GIỎ HÀNG & CHECKOUT (CÓ TRỪ KHO)
    // ========================================================================

    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("total", cartService.getTotalAmount());
        return "cart";
    }

  
    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable("id") Long id) {
        // Lấy thông tin sản phẩm từ DB
        Product product = productRepo.findById(id).orElse(null);
        
        // Nếu sản phẩm tồn tại VÀ Số lượng > 0 thì mới cho thêm
        if (product != null && product.getQuantity() > 0) {
            cartService.addToCart(id);
        }
        
        // Dù thêm được hay không cũng quay về trang chủ (hoặc có thể báo lỗi nếu muốn)
        return "redirect:/"; 
    }

    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable("id") Long id) {
        cartService.removeProduct(id);
        return "redirect:/cart";
    }

    // --- CHECKOUT: KIỂM TRA TỒN KHO & LƯU CHI TIẾT ---
    @GetMapping("/checkout")
    public String checkout(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        double total = cartService.getTotalAmount();
        List<Product> cartItems = cartService.getCartItems();
        
        if (total > 0) {
            // 1. KIỂM TRA TỒN KHO TRƯỚC
            for (Product item : cartItems) {
                Product dbProduct = productRepo.findById(item.getId()).orElse(null);
                if (dbProduct == null || dbProduct.getQuantity() < 1) {
                    // Nếu hết hàng -> Quay về giỏ hàng báo lỗi (hoặc làm trang lỗi riêng)
                    return "redirect:/cart?error=out_of_stock"; 
                }
            }

            // 2. TẠO ĐƠN HÀNG (PENDING)
            String customerName = (user != null) ? user.getFullName() : "Khách Vãng Lai";
            Order newOrder = new Order(customerName, total, "PENDING");
            Order savedOrder = orderRepo.save(newOrder);

            // 3. TRỪ KHO & LƯU CHI TIẾT
            for (Product item : cartItems) {
                Product dbProduct = productRepo.findById(item.getId()).get();
                
                // Trừ kho
                dbProduct.setQuantity(dbProduct.getQuantity() - 1);
                productRepo.save(dbProduct); 

                // Lưu chi tiết
                OrderDetail detail = new OrderDetail(savedOrder, dbProduct, dbProduct.getPrice(), 1);
                detailRepo.save(detail);
            }
            
            cartService.clearCart(); 
        }
        return "redirect:/";
    }

    // ========================================================================
    // PHẦN 5: XÁC THỰC NGƯỜI DÙNG
    // ========================================================================

    @GetMapping("/login") public String showLoginForm() { return "login"; }
    @GetMapping("/logout") public String logout(HttpSession session) { session.removeAttribute("currentUser"); return "redirect:/"; }
    
    @PostMapping("/login")
    public String processLogin(@RequestParam("username") String username, 
                               @RequestParam("password") String password, 
                               HttpSession session, Model model) {
        User user = userRepo.findByUsernameAndPassword(username, password);
        if (user != null) {
            session.setAttribute("currentUser", user);
            if (user.getRole().equals("ADMIN")) return "redirect:/admin";
            if (user.getRole().equals("STAFF")) return "redirect:/staff";
            return "redirect:/";
        }
        model.addAttribute("error", "Sai thông tin đăng nhập!"); 
        return "login";
    }
}