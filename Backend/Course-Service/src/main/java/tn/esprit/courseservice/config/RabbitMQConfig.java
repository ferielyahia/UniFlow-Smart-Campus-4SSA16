package tn.esprit.courseservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String COURSE_QUEUE = "courseQueue";
    public static final String COURSE_CLOSED_QUEUE = "courseClosedQueue";
    public static final String TEACHER_ASSIGNED_QUEUE = "teacherAssignedQueue";

    @Bean
    public Queue courseQueue() { return new Queue(COURSE_QUEUE, true); }

    @Bean
    public Queue courseClosedQueue() { return new Queue(COURSE_CLOSED_QUEUE, true); }

    @Bean
    public Queue teacherAssignedQueue() { return new Queue(TEACHER_ASSIGNED_QUEUE, true); }
}