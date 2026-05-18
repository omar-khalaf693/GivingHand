package com.g7_20236062_20236109_20236106_20236041_laila.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.*;
import java.time.LocalDateTime;

@Stateless
public class NotificationProducer {

    @Resource(mappedName = "java:jboss/jms/queue/NotificationQueue")
    private Queue queue;

    @Inject
    private JMSContext context;

    public void sendNotification(String eventType, String message, long userId) {
        try {
            MapMessage mapMessage = context.createMapMessage();
            mapMessage.setString("event_type", eventType);
            mapMessage.setString("message", message);
            mapMessage.setString("timestamp", LocalDateTime.now().toString());
            mapMessage.setLong("userId", userId);
            context.createProducer().send(queue, mapMessage);
            System.out.println("message sent from Producer:  " + eventType + " - " + message);
        } catch (Exception e) {
            System.out.println("error " + e.getMessage());
        }
    }
}