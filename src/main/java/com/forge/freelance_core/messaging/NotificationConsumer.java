package com.forge.freelance_core.messaging;

import com.forge.freelance_core.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {
    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void receiverNotification(String message) {

        System.out.println(" [Асинхронний Worker] Отримано нове завдання з черги!");
        System.out.println(" [Дані]: " + message);
        System.out.println(" [Асинхронний Worker] Email успішно відправлено фрілансеру.");
    }
}
