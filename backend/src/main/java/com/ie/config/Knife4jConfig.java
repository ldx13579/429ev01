package com.ie.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {
    
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("进出口管理系统 API")
                        .description("进出口管理系统接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("系统管理员")
                                .email("admin@example.com")));
    }
}
