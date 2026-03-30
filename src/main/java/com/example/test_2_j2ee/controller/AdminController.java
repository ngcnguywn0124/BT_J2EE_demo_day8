package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.service.CategoryService;
import com.example.test_2_j2ee.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalProducts",  productService.getAllProducts().size());
        model.addAttribute("totalCategories", categoryService.getAllCategories().size());
        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard";
    }
}