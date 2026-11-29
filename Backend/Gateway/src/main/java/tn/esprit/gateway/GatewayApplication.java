package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;

import java.net.URI;

@LoadBalancerClients({
        // Random pour Campus Life, pondere pour Timetable
        @LoadBalancerClient(name = "campus-life-service", configuration = CampusLifeLoadBalancerConfig.class),
        @LoadBalancerClient(name = "timetable-service", configuration = TimetableLoadBalancerConfig.class)
})
@EnableDiscoveryClient
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

//    @Bean
//    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
//        return builder.routes()
//                .route("CampusLife", r -> r.path("/events/**", "/registrations/**")
//                        .uri("http://localhost:8086"))
//                .build();
//    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("CampusLife", r -> r.path("/events/**", "/registrations/**")
                        .uri("lb://campus-life-service"))
                .route("Student", r -> r.path("/api/students/**", "/api/academic-years/**", "/api/enrollments/**")
                        .uri("lb://student-service"))
                .route("Course", r -> r.path("/api/courses/**")
                        .uri("lb://course-service"))
                .route("Timetable", r -> r.path("/api/timetables/**", "/api/sessions/**", "/api/time-slots/**")
                        .filters(f -> f
                                // Affiche dans la reponse le port de l'instance choisie
                                .filter((exchange, chain) -> {
                                    exchange.getResponse().beforeCommit(() -> {
                                        URI uri = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
                                        if (uri != null) {
                                            exchange.getResponse().getHeaders().set("X-Instance-Port", String.valueOf(uri.getPort()));
                                        }
                                        return Mono.empty();
                                    });
                                    return chain.filter(exchange);
                                })
                                .circuitBreaker(c -> c.setName("timetableCB")
                                        .setFallbackUri("forward:/fallback/timetable")))
                        .uri("lb://timetable-service"))
                .route("Attendance", r -> r.path("/api/attendance/**")
                        .uri("lb://attendance-service"))
                .route("Room", r -> r.path("/api/rooms/**")
                        .uri("lb://room-service"))
                // Documentation Swagger
                .route("CampusLifeDocs", r -> r.path("/campus-life/v3/api-docs")
                        .filters(f -> f.rewritePath("/campus-life/(?<segment>.*)", "/${segment}"))
                        .uri("lb://campus-life-service"))
                .route("StudentDocs", r -> r.path("/student/v3/api-docs")
                        .filters(f -> f.rewritePath("/student/(?<segment>.*)", "/${segment}"))
                        .uri("lb://student-service"))
                .route("CourseDocs", r -> r.path("/course/v3/api-docs")
                        .filters(f -> f.rewritePath("/course/(?<segment>.*)", "/${segment}"))
                        .uri("lb://course-service"))
                .route("TimetableDocs", r -> r.path("/timetable/v3/api-docs")
                        .filters(f -> f.rewritePath("/timetable/(?<segment>.*)", "/${segment}"))
                        .uri("lb://timetable-service"))
                .route("AttendanceDocs", r -> r.path("/attendance/v3/api-docs")
                        .filters(f -> f.rewritePath("/attendance/(?<segment>.*)", "/${segment}"))
                        .uri("lb://attendance-service"))
                .route("RoomDocs", r -> r.path("/room/v3/api-docs")
                        .filters(f -> f.rewritePath("/room/(?<segment>.*)", "/${segment}"))
                        .uri("lb://room-service"))
                .build();
    }

    }
