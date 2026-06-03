package com.re.bt3.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho thanh toán quốc tế
 * Không chứa trường OTP - OTP được truyền qua Header X-OTP
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InternationalPaymentRequest {
    private Double amount;
    private String currency;
}
