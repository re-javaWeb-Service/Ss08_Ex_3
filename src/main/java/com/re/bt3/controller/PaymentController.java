package com.re.bt3.controller;

import com.re.bt3.dto.DomesticPaymentRequest;
import com.re.bt3.dto.InternationalPaymentRequest;
import com.re.bt3.dto.RefundRequest;
import com.re.bt3.entity.Transaction;
import com.re.bt3.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller xử lý các API endpoint thanh toán
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    /**
     * POST /api/payments/domestic
     * Thanh toán nội địa - Không yêu cầu bảo mật cao
     */
    @PostMapping("/domestic")
    public ResponseEntity<?> processDomesticPayment(@Valid @RequestBody DomesticPaymentRequest request) {
        Transaction transaction = paymentService.processDomesticPayment(
            request.getAmount(),
            request.getCurrency()
        );
        
        return ResponseEntity.status(HttpStatus.OK).body(buildSuccessResponse(
            "Thanh toán nội địa thành công",
            transaction
        ));
    }
    
    /**
     * POST /api/payments/international
     * Thanh toán quốc tế - Yêu cầu OTP thông qua Header X-OTP
     * Header: X-OTP = "123456"
     */
    @PostMapping("/international")
    public ResponseEntity<?> processInternationalPayment(
            @Valid @RequestBody InternationalPaymentRequest request,
            @RequestHeader(value = "X-OTP", required = false) String otp) {
        
        Transaction transaction = paymentService.processInternationalPayment(
            request.getAmount(),
            request.getCurrency()
        );
        
        return ResponseEntity.status(HttpStatus.OK).body(buildSuccessResponse(
            "Thanh toán quốc tế thành công",
            transaction
        ));
    }
    
    /**
     * POST /api/payments/refund
     * Hoàn tiền - Yêu cầu quyền MANAGER thông qua Header X-Role
     * Header: X-Role = "MANAGER"
     */
    @PostMapping("/refund")
    public ResponseEntity<?> processRefund(
            @Valid @RequestBody RefundRequest request,
            @RequestHeader(value = "X-Role", required = false) String role) {
        
        Transaction transaction = paymentService.processRefund(
            request.getTransactionCode(),
            request.getAmount()
        );
        
        return ResponseEntity.status(HttpStatus.OK).body(buildSuccessResponse(
            "Hoàn tiền thành công",
            transaction
        ));
    }
    
    /**
     * Helper method để xây dựng response thành công
     */
    private Map<String, Object> buildSuccessResponse(String message, Transaction transaction) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", transaction);
        return response;
    }
}
