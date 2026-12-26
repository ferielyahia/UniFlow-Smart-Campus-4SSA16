package com.uniflow.room_service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PortController {

    @Value("${server.port}")
    private String port;

    @GetMapping("/api/port")
    public Map<String, String> port() {
        return Map.of("service", "room-service", "port", port);
    }
}