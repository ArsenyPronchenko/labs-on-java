package com.pronchenko.labs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.pronchenko.labs")
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}