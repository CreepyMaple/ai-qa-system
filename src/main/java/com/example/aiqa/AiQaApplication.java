package com.example.aiqa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.example.aiqa.mapper")
@SpringBootApplication
public class AiQaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiQaApplication.class, args);
    }
}
