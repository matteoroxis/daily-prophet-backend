package com.dailyprophet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DailyProphetApplication {

    public static void main(String[] args) {
        SpringApplication.run(DailyProphetApplication.class, args);
    }
}
