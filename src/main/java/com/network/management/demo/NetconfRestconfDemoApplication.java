package com.network.management.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NetconfRestconfDemoApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                NetconfRestconfDemoApplication.class,
                args
        );
    }
}