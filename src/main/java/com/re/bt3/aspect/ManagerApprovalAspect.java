package com.re.bt3.aspect;

import com.re.bt3.exception.InsufficientPermissionException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Aspect xử lý kiểm tra quyền MANAGER cho các phương thức được đánh dấu @RequireManagerApproval
 * Sử dụng @annotation pointcut để đảm bảo tính linh hoạt và bao đóng
 */
@Aspect
@Component
public class ManagerApprovalAspect {
    
    private static final String REQUIRED_ROLE = "MANAGER";
    private static final String ROLE_HEADER = "X-Role";
    
    /**
     * Before advice: Kiểm tra quyền MANAGER trước khi phương thức được thực thi
     * @annotation(...) đảm bảo chỉ các phương thức có annotation mới bị intercept
     */
    @Before("@annotation(com.re.bt3.annotation.RequireManagerApproval)")
    public void validateManagerApproval(JoinPoint joinPoint) {
        // Lấy HTTP request từ context
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (attributes == null) {
            throw new InsufficientPermissionException("Không tìm thấy HTTP Request context");
        }
        
        HttpServletRequest request = attributes.getRequest();
        String roleFromHeader = request.getHeader(ROLE_HEADER);
        
        // Kiểm tra quyền
        if (roleFromHeader == null || roleFromHeader.isEmpty()) {
            throw new InsufficientPermissionException("Header '" + ROLE_HEADER + "' là bắt buộc");
        }
        
        if (!roleFromHeader.equals(REQUIRED_ROLE)) {
            throw new InsufficientPermissionException(
                "Quyền truy cập bị từ chối. Chỉ " + REQUIRED_ROLE + " mới có quyền. Bạn là: " + roleFromHeader
            );
        }
        
        System.out.println("[Manager Approval Aspect] ✓ Quyền MANAGER xác thực thành công cho phương thức: " + joinPoint.getSignature().getName());
    }
}
