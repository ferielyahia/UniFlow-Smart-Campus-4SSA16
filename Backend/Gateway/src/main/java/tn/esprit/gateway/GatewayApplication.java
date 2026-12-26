package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@LoadBalancerClients(defaultConfiguration = RandomLoadBalancerConfig.class)
//si c'était pour tous les microservices on utilise une seule classe avec
//@LoadBalancerClients(defaultConfiguration = RandomLoadBalancerConfig.class)
//pour un seul microservice @LoadBalancerClient(name = "campus-life-service", configuration = RandomLoadBalancerConfig.class)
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

//    @Bean
//    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
//        return builder.routes()
//                .route("CampusLife", r -> r.path("/events/**", "/registrations/**")
//                        .uri("lb://campus-life-service"))
//                .route("Student", r -> r.path("/api/students/**", "/api/academic-years/**", "/api/enrollments/**")
//                        .uri("lb://student-service"))
//                .route("Course", r -> r.path("/api/courses/**")
//                        .uri("lb://course-service"))
//                .route("Timetable", r -> r.path("/api/timetable/**")
//                        .uri("lb://timetable-service"))
//                .route("Attendance", r -> r.path("/api/attendance/**")
//                        .uri("lb://attendance-service"))
//                .route("Room", r -> r.path("/api/rooms/**")
//                        .uri("lb://room-service"))
//                // Documentation Swagger
//                .route("CampusLifeDocs", r -> r.path("/campus-life/v3/api-docs")
//                        .filters(f -> f.rewritePath("/campus-life/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://campus-life-service"))
//                .route("StudentDocs", r -> r.path("/student/v3/api-docs")
//                        .filters(f -> f.rewritePath("/student/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://student-service"))
//                .route("CourseDocs", r -> r.path("/course/v3/api-docs")
//                        .filters(f -> f.rewritePath("/course/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://course-service"))
//                .route("TimetableDocs", r -> r.path("/timetable/v3/api-docs")
//                        .filters(f -> f.rewritePath("/timetable/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://timetable-service"))
//                .route("AttendanceDocs", r -> r.path("/attendance/v3/api-docs")
//                        .filters(f -> f.rewritePath("/attendance/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://attendance-service"))
//                .route("RoomDocs", r -> r.path("/room/v3/api-docs")
//                        .filters(f -> f.rewritePath("/room/(?<segment>.*)", "/${segment}"))
//                        .uri("lb://room-service"))
//                .build();
//    }

    }
