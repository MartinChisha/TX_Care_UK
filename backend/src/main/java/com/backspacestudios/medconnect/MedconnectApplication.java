package com.backspacestudios.medconnect;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MedconnectApplication {
    public static void main(String[] args) {
        SpringApplication.run(MedconnectApplication.class, args);
    }
}