package com.ie;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ie.mapper")
public class ImportExportApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ImportExportApplication.class, args);
    }
}
