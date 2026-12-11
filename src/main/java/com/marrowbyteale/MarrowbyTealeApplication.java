package com.marrowbyteale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the one Spring Boot application (design §1). Feature packages sit beside this class
 * under {@code com.marrowbyteale} (design §3.2), so component scanning finds them all.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MarrowbyTealeApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarrowbyTealeApplication.class, args);
    }
}
