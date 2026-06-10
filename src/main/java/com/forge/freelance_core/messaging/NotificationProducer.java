package com.forge.freelance_core.messaging;

import com.forge.freelance_core.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationProducer {
    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void sendBidAcceptedNotification(String freelancerEmail, String projectTitle) {
        String message = String.format("Фрілансеру %s: Вашу ставку на проект '%s' було прийнято!", freelancerEmail, projectTitle);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                message
        );
        System.out.println(" [x] Подія відправлена в RabbitMQ: " +message);
    }
}
