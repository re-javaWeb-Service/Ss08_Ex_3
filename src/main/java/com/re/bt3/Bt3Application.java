package com.re.bt3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring Boot Application - Multi-National Payment Gateway
 * Sử dụng Custom AOP Annotation để xử lý bảo mật
 */
@SpringBootApplication
@EnableAspectJAutoProxy
public class Bt3Application {

    public static void main(String[] args) {
        SpringApplication.run(Bt3Application.class, args);
    }

}
