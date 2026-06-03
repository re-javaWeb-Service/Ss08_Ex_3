package com.re.bt3.service;

import com.re.bt3.annotation.RequireManagerApproval;
import com.re.bt3.annotation.RequireOtp;
import com.re.bt3.entity.Transaction;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Service xử lý các giao dịch thanh toán
 * KHÔNG CHỨA BẤT KỲ LỌC BẢO MẬT NÀO - Tất cả được xử lý bởi AOP Aspect
 */
@Service
public class PaymentService {
    
    private static final AtomicLong transactionCounter = new AtomicLong(1);
    
    /**
     * Thanh toán nội địa - Không yêu cầu bảo mật cao
     */
    public Transaction processDomesticPayment(Double amount, String currency) {
        return new Transaction(
            transactionCounter.getAndIncrement(),
            "TXN" + String.format("%09d", System.currentTimeMillis() % 1_000_000_000),
            amount,
            currency,
            "DOMESTIC"
        );
    }
    
    /**
     * Thanh toán quốc tế - YÊU CẦU OTP
     * Aspect sẽ kiểm tra X-OTP Header trước khi phương thức này được gọi
     */
    @RequireOtp
    public Transaction processInternationalPayment(Double amount, String currency) {
        return new Transaction(
            transactionCounter.getAndIncrement(),
            "TXN" + String.format("%09d", System.currentTimeMillis() % 1_000_000_000),
            amount,
            currency,
            "INTERNATIONAL"
        );
    }
    
    /**
     * Hoàn tiền - YÊU CẦU QUYỀN MANAGER
     * Aspect sẽ kiểm tra X-Role Header trước khi phương thức này được gọi
     */
    @RequireManagerApproval
    public Transaction processRefund(String transactionCode, Double amount) {
        return new Transaction(
            transactionCounter.getAndIncrement(),
            transactionCode,
            amount,
            "VND",
            "REFUND"
        );
    }
}
