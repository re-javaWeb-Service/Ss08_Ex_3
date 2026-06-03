package com.re.bt3.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom Annotation để yêu cầu quyền MANAGER
 * Được áp dụng trên các phương thức cần kiểm tra quyền từ Header
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireManagerApproval {
}
