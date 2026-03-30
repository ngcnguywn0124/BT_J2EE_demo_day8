package com.example.test_2_j2ee.dto;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private UUID productId;
    private String productName;
    private Double price;
    private Integer quantity;
    private String imageUrl;

    public Double getSubtotal() {
        return price * quantity;
    }
}