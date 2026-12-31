package tn.esprit.courseservice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.courseservice.config.RabbitMQConfig;

@Service
public class CourseProducer {

    private final RabbitTemplate rabbitTemplate;

    public CourseProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        send(RabbitMQConfig.COURSE_QUEUE, message);
    }

    public void envoyerCoursFerme(String message) {
        send(RabbitMQConfig.COURSE_CLOSED_QUEUE, message);
    }

    public void envoyerAffectation(String message) {
        send(RabbitMQConfig.TEACHER_ASSIGNED_QUEUE, message);
    }

    private void send(String queue, String message) {
        rabbitTemplate.convertAndSend(queue, message);
        System.out.println("Envoyé à " + queue + " : " + message);
    }
}