package com.orbita.satellite.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SatelliteDataApplication {

    public static void main(String[] args) {
        SpringApplication.run(SatelliteDataApplication.class, args);
    }

}
