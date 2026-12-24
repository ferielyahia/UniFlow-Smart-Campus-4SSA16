package com.uniflow.campuslife;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
@OpenAPIDefinition(servers = @Server(url = "/"))
public class CampusLifeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLifeServiceApplication.class, args);
    }
}
