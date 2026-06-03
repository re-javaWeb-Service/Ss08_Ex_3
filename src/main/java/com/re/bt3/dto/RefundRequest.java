package com.re.bt3.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho yêu cầu hoàn tiền
 * Có validation regex cho transactionCode để chống SQL Injection/XSS
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    /**
     * Transaction code với pattern validation
     * Chỉ cho phép: TXN + 3-10 chữ số
     * Từ chối: chuỗi độc hại, kí tự đặc biệt, hoặc mệnh đề SQL
     */
    @Pattern(
        regexp = "^TXN\\d{3,10}$",
        message = "Transaction code phải có định dạng TXN + 3-10 chữ số (ví dụ: TXN123)"
    )
    private String transactionCode;
    
    private Double amount;
}
