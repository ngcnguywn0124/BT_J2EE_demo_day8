package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.model.Category;
import com.example.test_2_j2ee.model.Product;
import com.example.test_2_j2ee.service.CategoryService;
import com.example.test_2_j2ee.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    // Danh sách sản phẩm
    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("activePage", "products");
        return "admin/products/list";
    }

    // Form thêm mới
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("activePage", "products");
        return "admin/products/form";
    }

    // Form chỉnh sửa
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        Product product = productService.getProductById(id);
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("product", product);
        model.addAttribute("categories", categories);
        model.addAttribute("activePage", "products");
        return "admin/products/form";
    }

    // Lưu (thêm mới hoặc cập nhật)
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("product") Product product,
                       BindingResult result,
                       @RequestParam(required = false) UUID categoryId,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("activePage", "products");
            return "admin/products/form";
        }

        // Gán category
        if (categoryId != null) {
            Category cat = categoryService.getCategoryById(categoryId);
            product.setCategory(cat);
        }

        boolean isNew = (product.getProductId() == null);
        if (isNew) {
            productService.createProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công!");
        } else {
            productService.updateProduct(product.getProductId(), product);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công!");
        }
        return "redirect:/admin/products";
    }

    // Xóa sản phẩm
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
}