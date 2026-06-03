package com.re.bt3.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho thanh toán nội địa
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DomesticPaymentRequest {
    private Double amount;
    private String currency;
}
