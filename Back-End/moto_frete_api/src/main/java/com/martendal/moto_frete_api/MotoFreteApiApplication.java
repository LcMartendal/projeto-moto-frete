package com.martendal.moto_frete_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MotoFreteApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(MotoFreteApiApplication.class, args);
    }
}
