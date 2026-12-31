package com.ediso.practice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ediso.practice.mapper")
public class PracticeDiagnosisApplication {
//1
    public static void main(String[] args) {
        SpringApplication.run(PracticeDiagnosisApplication.class, args);
    }
}
