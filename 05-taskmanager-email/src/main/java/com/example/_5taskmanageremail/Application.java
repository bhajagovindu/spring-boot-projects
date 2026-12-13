package com.example._5taskmanageremail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // activates @Scheduled methods across the whole app
@EnableCaching  // activates @Cacheable / @CacheEvict across the whole app
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
