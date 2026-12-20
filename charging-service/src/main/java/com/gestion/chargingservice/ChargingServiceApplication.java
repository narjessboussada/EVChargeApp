package com.gestion.chargingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// @EnableFeignClients : active les clients declares avec @FeignClient
@SpringBootApplication
@EnableFeignClients
public class ChargingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChargingServiceApplication.class, args);
    }
}