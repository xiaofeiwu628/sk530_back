package com.sdkjdx.sk530_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity // 确保此注解存在
public class Sk530BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(Sk530BackendApplication.class, args);
    }

}
