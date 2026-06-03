package com.re.bt3.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Transaction entity - Đại diện cho một giao dịch thanh toán
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private Long id;
    private String transactionCode;
    private Double amount;
    private String currency;
    private String type;  // DOMESTIC, INTERNATIONAL, REFUND
}
