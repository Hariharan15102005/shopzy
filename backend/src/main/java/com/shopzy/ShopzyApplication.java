package com.shopzy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Main entry point for the SHOPZY Modular Monolith backend application.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ShopzyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopzyApplication.class, args);
    }
}
