package com.example.test_2_j2ee.service;

import com.example.test_2_j2ee.dto.CartItem;
import com.example.test_2_j2ee.model.Product;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final String CART_SESSION_KEY = "CART";

    private final ProductService productService;

    // Lấy giỏ hàng từ session
    @SuppressWarnings("unchecked")
    public List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    // Câu 5: Thêm sản phẩm vào giỏ hàng (lưu vào session, có quantity)
    public void addToCart(HttpSession session, UUID productId, int quantity) {
        List<CartItem> cart = getCart(session);
        Product product = productService.getProductById(productId);

        // Kiểm tra sản phẩm đã có trong giỏ chưa
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                // Nếu đã có → cộng thêm số lượng
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        // Chưa có → thêm mới
        CartItem newItem = CartItem.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .price(product.getPrice())
                .quantity(quantity)
                .imageUrl(product.getImageUrl())
                .build();
        cart.add(newItem);
    }

    // Cập nhật số lượng sản phẩm trong giỏ
    public void updateQuantity(HttpSession session, UUID productId, int quantity) {
        List<CartItem> cart = getCart(session);
        if (quantity <= 0) {
            removeFromCart(session, productId);
            return;
        }
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    // Xóa sản phẩm khỏi giỏ
    public void removeFromCart(HttpSession session, UUID productId) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getProductId().equals(productId));
    }

    // Xóa toàn bộ giỏ hàng
    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    // Tính tổng tiền
    public Double getTotalAmount(HttpSession session) {
        return getCart(session).stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    // Đếm số lượng item trong giỏ
    public int getCartItemCount(HttpSession session) {
        return getCart(session).stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}