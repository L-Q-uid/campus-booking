package com.resume.campusbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class CampusBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusBookingApplication.class, args);
    }
}
