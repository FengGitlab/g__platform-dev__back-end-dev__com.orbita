package com.orbita.obdreq.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan("${spring.jpa.entity-scan}")
public class ObdreqDataApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObdreqDataApplication.class, args);
    }

}
