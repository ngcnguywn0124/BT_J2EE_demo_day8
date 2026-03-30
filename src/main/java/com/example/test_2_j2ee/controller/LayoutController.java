package com.example.test_2_j2ee.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LayoutController {

    // Redirect trang chủ vào shop
    @GetMapping("/")
    public String index() {
        return "redirect:/shop";
    }

    // Trang đăng nhập (Spring Security POST /login tự xử lý)
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Các trang admin quản lý (giữ lại từ code cũ)
    @GetMapping("/categories")
    public String categories() {
        return "categories";
    }

    @GetMapping("/products")
    public String products() {
        return "products";
    }
}