package com.example.dapaijizhang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DapaijizhangApplication {

    public static void main(String[] args) {
        SpringApplication.run(DapaijizhangApplication.class, args);
    }
}
