package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.model.Category;
import com.example.test_2_j2ee.model.Product;
import com.example.test_2_j2ee.service.CartService;
import com.example.test_2_j2ee.service.CategoryService;
import com.example.test_2_j2ee.service.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CartService cartService;

    @GetMapping
    public String shop(
            @RequestParam(defaultValue = "")         String  keyword,
            @RequestParam(required = false)          UUID    categoryId,
            // FIX: đổi default từ "createdAt" → "created_at" (tên cột DB thực)
            @RequestParam(defaultValue = "created_at") String sortBy,
            @RequestParam(defaultValue = "desc")     String  sortDir,
            @RequestParam(defaultValue = "0")        int     page,
            Model model,
            HttpSession session) {

        int pageSize = 5;

        Page<Product> productPage = productService.searchProducts(
                keyword, categoryId, sortBy, sortDir, page, pageSize);

        List<Category> categories = categoryService.getAllCategories();

        String nextSortDir = "asc".equals(sortDir) ? "desc" : "asc";

        model.addAttribute("products",       productPage.getContent());
        model.addAttribute("currentPage",    page);
        model.addAttribute("totalPages",     productPage.getTotalPages());
        model.addAttribute("totalElements",  productPage.getTotalElements());
        model.addAttribute("keyword",        keyword);
        model.addAttribute("categoryId",     categoryId);
        model.addAttribute("sortBy",         sortBy);
        model.addAttribute("sortDir",        sortDir);
        model.addAttribute("nextSortDir",    nextSortDir);
        model.addAttribute("categories",     categories);
        model.addAttribute("cartItemCount",  cartService.getCartItemCount(session));

        return "shop";
    }
}