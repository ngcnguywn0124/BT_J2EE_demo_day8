package com.example.test_2_j2ee.service;

import com.example.test_2_j2ee.dto.CartItem;
import com.example.test_2_j2ee.dto.CheckoutRequest;
import com.example.test_2_j2ee.model.Order;
import com.example.test_2_j2ee.model.OrderDetail;
import com.example.test_2_j2ee.model.Product;
import com.example.test_2_j2ee.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;

    // Câu 7: Đặt hàng (Checkout)
    @Transactional
    public Order checkout(HttpSession session, CheckoutRequest request) {
        List<CartItem> cartItems = cartService.getCart(session);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống!");
        }

        // Tính tổng tiền
        double totalAmount = cartService.getTotalAmount(session);

        // Tạo Order
        Order order = Order.builder()
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .customerAddress(request.getCustomerAddress())
                .totalAmount(totalAmount)
                .status("PENDING")
                .orderDetails(new ArrayList<>())
                .build();

        // Lưu Order Detail cho từng sản phẩm trong giỏ
        for (CartItem cartItem : cartItems) {
            Product product = productService.getProductById(cartItem.getProductId());

            OrderDetail detail = OrderDetail.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .unitPrice(cartItem.getPrice())
                    .subtotal(cartItem.getSubtotal())
                    .build();

            order.getOrderDetails().add(detail);
        }

        // Lưu order (cascade sẽ tự lưu order details)
        Order savedOrder = orderRepository.save(order);

        // Xóa giỏ hàng sau khi đặt hàng thành công
        cartService.clearCart(session);

        return savedOrder;
    }
}