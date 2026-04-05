package com.iventory.inventory_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.iventory.inventory_system",
    "controller",
    "service",
    "repository",
    "model",
    "config",
    "filter",
    "util",
    "dto",
    "exception"
})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = "model")
public class InventorySystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventorySystemApplication.class, args);
    }
}