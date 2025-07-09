package com.virtustrike.gaming.pvt.software;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApplicationConfig {

    public static void main(String[] args) {
        SpringApplication.run(ApplicationConfig.class, args);
        System.out.println("VirtuStrike-Management application started successfully!");
    }
} 