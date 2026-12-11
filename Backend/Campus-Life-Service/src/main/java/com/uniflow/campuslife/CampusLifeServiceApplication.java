package com.uniflow.campuslife;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.uniflow.campuslife.Client")
@OpenAPIDefinition(servers = @Server(url = "/"))
public class CampusLifeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLifeServiceApplication.class, args);
    }
}
