package com.re.bt3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.re.bt3.dto.DomesticPaymentRequest;
import com.re.bt3.dto.InternationalPaymentRequest;
import com.re.bt3.dto.RefundRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration Test cho Multi-National Payment Gateway
 * Kiểm tra toàn bộ flow từ Controller → Aspect → Service
 */
@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String DOMESTIC_ENDPOINT = "/api/payments/domestic";
    private static final String INTERNATIONAL_ENDPOINT = "/api/payments/international";
    private static final String REFUND_ENDPOINT = "/api/payments/refund";
    private static final String VALID_OTP = "123456";
    private static final String MANAGER_ROLE = "MANAGER";
    
    // ==================== TEST: Thanh toán nội địa ====================
    
    @Test
    public void testDomesticPayment_Success() throws Exception {
        DomesticPaymentRequest request = new DomesticPaymentRequest(500000.0, "VND");
        
        mockMvc.perform(post(DOMESTIC_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Thanh toán nội địa thành công"))
                .andExpect(jsonPath("$.data.type").value("DOMESTIC"))
                .andExpect(jsonPath("$.data.amount").value(500000.0))
                .andExpect(jsonPath("$.data.currency").value("VND"));
    }
    
    // ==================== TEST: Thanh toán quốc tế ====================
    
    @Test
    public void testInternationalPayment_WithValidOTP_Success() throws Exception {
        InternationalPaymentRequest request = new InternationalPaymentRequest(200.0, "USD");
        
        mockMvc.perform(post(INTERNATIONAL_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-OTP", VALID_OTP)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Thanh toán quốc tế thành công"))
                .andExpect(jsonPath("$.data.type").value("INTERNATIONAL"))
                .andExpect(jsonPath("$.data.amount").value(200.0))
                .andExpect(jsonPath("$.data.currency").value("USD"));
    }
    
    @Test
    public void testInternationalPayment_NoOTP_Unauthorized() throws Exception {
        InternationalPaymentRequest request = new InternationalPaymentRequest(200.0, "USD");
        
        mockMvc.perform(post(INTERNATIONAL_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_OTP"))
                .andExpect(jsonPath("$.message").containsString("X-OTP"));
    }
    
    @Test
    public void testInternationalPayment_InvalidOTP_Unauthorized() throws Exception {
        InternationalPaymentRequest request = new InternationalPaymentRequest(200.0, "USD");
        
        mockMvc.perform(post(INTERNATIONAL_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-OTP", "999999")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_OTP"))
                .andExpect(jsonPath("$.message").containsString("không hợp lệ"));
    }
    
    @Test
    public void testInternationalPayment_EmptyOTP_Unauthorized() throws Exception {
        InternationalPaymentRequest request = new InternationalPaymentRequest(200.0, "USD");
        
        mockMvc.perform(post(INTERNATIONAL_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-OTP", "")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_OTP"));
    }
    
    // ==================== TEST: Hoàn tiền ====================
    
    @Test
    public void testRefund_WithManagerRole_Success() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Hoàn tiền thành công"))
                .andExpect(jsonPath("$.data.type").value("REFUND"))
                .andExpect(jsonPath("$.data.transactionCode").value("TXN123456"))
                .andExpect(jsonPath("$.data.amount").value(100.0));
    }
    
    @Test
    public void testRefund_NoRole_Forbidden() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_PERMISSION"))
                .andExpect(jsonPath("$.message").containsString("X-Role"));
    }
    
    @Test
    public void testRefund_UserRole_Forbidden() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", "USER")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_PERMISSION"))
                .andExpect(jsonPath("$.message").containsString("MANAGER"));
    }
    
    @Test
    public void testRefund_AdminRole_Forbidden() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", "ADMIN")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_PERMISSION"));
    }
    
    @Test
    public void testRefund_EmptyRole_Forbidden() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", "")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
    
    // ==================== TEST: Validation (Anti-SQL Injection) ====================
    
    @Test
    public void testRefund_InvalidTransactionCode_BadRequest() throws Exception {
        // SQL Injection attempt
        RefundRequest request = new RefundRequest("TXN999' OR '1'='1", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.transactionCode").exists());
    }
    
    @Test
    public void testRefund_TransactionCodeWithSpecialCharacters_BadRequest() throws Exception {
        // XSS attempt
        RefundRequest request = new RefundRequest("TXN<script>alert('xss')</script>", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }
    
    @Test
    public void testRefund_TransactionCodeNotStartWithTXN_BadRequest() throws Exception {
        RefundRequest request = new RefundRequest("INVALID123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.transactionCode").exists());
    }
    
    @Test
    public void testRefund_TransactionCodeTooShort_BadRequest() throws Exception {
        RefundRequest request = new RefundRequest("TXN12", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.transactionCode").exists());
    }
    
    @Test
    public void testRefund_TransactionCodeTooLong_BadRequest() throws Exception {
        RefundRequest request = new RefundRequest("TXN12345678901", 100.0); // 11 digits > 10
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.transactionCode").exists());
    }
    
    @Test
    public void testRefund_TransactionCodeWithLetters_BadRequest() throws Exception {
        RefundRequest request = new RefundRequest("TXNABC123456", 100.0);
        
        mockMvc.perform(post(REFUND_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Role", MANAGER_ROLE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.transactionCode").exists());
    }
    
    @Test
    public void testRefund_ValidTransactionCodeVariations() throws Exception {
        String[] validCodes = {"TXN123", "TXN1234567", "TXN1234567890"};
        
        for (String code : validCodes) {
            RefundRequest request = new RefundRequest(code, 100.0);
            
            mockMvc.perform(post(REFUND_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Role", MANAGER_ROLE)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }
}
