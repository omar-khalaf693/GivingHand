package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.Notification;
import com.g7_20236062_20236109_20236106_20236041_laila.model.User;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.MapMessage;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@MessageDriven(name = "NotificationMDB", activationConfig = {
        @ActivationConfigProperty(
                propertyName = "destinationLookup",
                propertyValue = "queue/NotificationQueue"
        ),
        @ActivationConfigProperty(
                propertyName = "destinationType",
                propertyValue = "jakarta.jms.Queue"
        )
})
public class NotificationMDB implements MessageListener {

    @PersistenceContext(unitName = "PU")
    private EntityManager em;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof MapMessage) {
                MapMessage mapMessage = (MapMessage) message;

                String eventType = mapMessage.getString("event_type");
                String msg = mapMessage.getString("message");
                String timestamp = mapMessage.getString("timestamp");
                long userId = mapMessage.getLong("userId");

                System.out.println("message received from MDB " + eventType + " - " + msg);

                Notification notification = new Notification();
                notification.setEventType(eventType);
                notification.setMessage(msg);
                notification.setLocalDateTime(timestamp);
                notification.setUser(em.find(User.class, userId));
                em.persist(notification);

            } else {
                System.out.println("Incorrect Message Type!");
            }
        } catch (Exception e) {
            System.out.println("error " + e.getMessage());
        }
    }
}