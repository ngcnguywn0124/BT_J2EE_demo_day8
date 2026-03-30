package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.model.Category;
import com.example.test_2_j2ee.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    // Danh sách danh mục
    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("activePage", "categories");
        return "admin/categories/list";
    }

    // Form thêm mới
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("activePage", "categories");
        return "admin/categories/form";
    }

    // Form chỉnh sửa
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        model.addAttribute("activePage", "categories");
        return "admin/categories/form";
    }

    // Lưu
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("activePage", "categories");
            return "admin/categories/form";
        }

        boolean isNew = (category.getCategoryId() == null);
        if (isNew) {
            categoryService.createCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục thành công!");
        } else {
            categoryService.updateCategory(category.getCategoryId(), category);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công!");
        }
        return "redirect:/admin/categories";
    }

    // Xóa
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Không thể xóa danh mục (có thể đang có sản phẩm thuộc danh mục này).");
        }
        return "redirect:/admin/categories";
    }
}