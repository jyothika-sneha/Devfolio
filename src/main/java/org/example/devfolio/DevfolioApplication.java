package org.example.devfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class DevfolioApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevfolioApplication.class, args);
    }

}
