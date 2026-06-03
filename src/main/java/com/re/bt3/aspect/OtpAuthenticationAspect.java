package com.re.bt3.aspect;

import com.re.bt3.exception.InvalidOtpException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Aspect xử lý xác thực OTP cho các phương thức được đánh dấu @RequireOtp
 * Sử dụng @annotation pointcut để đảm bảo tính linh hoạt và bao đóng
 */
@Aspect
@Component
public class OtpAuthenticationAspect {
    
    private static final String DEFAULT_OTP = "123456";
    private static final String OTP_HEADER = "X-OTP";
    
    /**
     * Before advice: Kiểm tra OTP trước khi phương thức được thực thi
     * @annotation(...) đảm bảo chỉ các phương thức có annotation mới bị intercept
     */
    @Before("@annotation(com.re.bt3.annotation.RequireOtp)")
    public void validateOtp(JoinPoint joinPoint) {
        // Lấy HTTP request từ context
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (attributes == null) {
            throw new InvalidOtpException("Không tìm thấy HTTP Request context");
        }
        
        HttpServletRequest request = attributes.getRequest();
        String otpFromHeader = request.getHeader(OTP_HEADER);
        
        // Kiểm tra OTP
        if (otpFromHeader == null || otpFromHeader.isEmpty()) {
            throw new InvalidOtpException("Header '" + OTP_HEADER + "' là bắt buộc");
        }
        
        if (!otpFromHeader.equals(DEFAULT_OTP)) {
            throw new InvalidOtpException("OTP không hợp lệ. OTP phải là: " + DEFAULT_OTP);
        }
        
        System.out.println("[OTP Aspect] ✓ OTP xác thực thành công cho phương thức: " + joinPoint.getSignature().getName());
    }
}
