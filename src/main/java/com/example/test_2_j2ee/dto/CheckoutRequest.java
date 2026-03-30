package com.example.test_2_j2ee.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutRequest {
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;
}