package com.relayfreight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RelayFreightApplication {
    public static void main(String[] args) {
        SpringApplication.run(RelayFreightApplication.class, args);
    }
}
