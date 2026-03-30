package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.dto.CartItem;
import com.example.test_2_j2ee.dto.CheckoutRequest;
import com.example.test_2_j2ee.model.Order;
import com.example.test_2_j2ee.service.CartService;
import com.example.test_2_j2ee.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;

    // Câu 5: Thêm vào giỏ hàng (Add to Cart)
    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam UUID productId,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        cartService.addToCart(session, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm sản phẩm vào giỏ hàng!");

        // Quay lại trang shop với các params hiện tại
        String redirectUrl = "/shop?keyword=" + keyword
                + "&sortBy=" + sortBy
                + "&sortDir=" + sortDir
                + "&page=" + page;
        if (categoryId != null) {
            redirectUrl += "&categoryId=" + categoryId;
        }
        return "redirect:" + redirectUrl;
    }

    // Câu 6: Trang giỏ hàng
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = cartService.getCart(session);
        double totalAmount = cartService.getTotalAmount(session);

        model.addAttribute("cartItems", cart);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));

        return "cart";
    }

    // Cập nhật số lượng trong giỏ
    @PostMapping("/cart/update")
    public String updateCart(
            @RequestParam UUID productId,
            @RequestParam int quantity,
            HttpSession session) {
        cartService.updateQuantity(session, productId, quantity);
        return "redirect:/cart";
    }

    // Xóa sản phẩm khỏi giỏ
    @PostMapping("/cart/remove")
    public String removeFromCart(
            @RequestParam UUID productId,
            HttpSession session) {
        cartService.removeFromCart(session, productId);
        return "redirect:/cart";
    }

    // Câu 7: Trang Checkout
    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        List<CartItem> cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("cartItems", cart);
        model.addAttribute("totalAmount", cartService.getTotalAmount(session));
        model.addAttribute("checkoutRequest", new CheckoutRequest());
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));

        return "checkout";
    }

    // Câu 7: Xử lý đặt hàng
    @PostMapping("/checkout")
    public String processCheckout(
            @ModelAttribute CheckoutRequest checkoutRequest,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.checkout(session, checkoutRequest);
            redirectAttributes.addFlashAttribute("orderId", order.getOrderId());
            redirectAttributes.addFlashAttribute("totalAmount", order.getTotalAmount());
            return "redirect:/order-success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("cartItems", cartService.getCart(session));
            model.addAttribute("totalAmount", cartService.getTotalAmount(session));
            model.addAttribute("checkoutRequest", checkoutRequest);
            return "checkout";
        }
    }

    // Trang xác nhận đặt hàng thành công
    @GetMapping("/order-success")
    public String orderSuccess() {
        return "order-success";
    }
}