package com.ais.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class AISTrackerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AISTrackerApplication.class, args);
    }
}
