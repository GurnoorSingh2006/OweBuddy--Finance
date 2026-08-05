package com.owebuddy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class OweBuddyApplication {
    public static void main(String[] args) {
        SpringApplication.run(OweBuddyApplication.class, args);
    }
}
