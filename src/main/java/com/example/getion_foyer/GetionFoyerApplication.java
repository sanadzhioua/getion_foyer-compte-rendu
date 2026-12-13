package com.example.getion_foyer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GetionFoyerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GetionFoyerApplication.class, args);
    }

}
