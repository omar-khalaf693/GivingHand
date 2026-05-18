package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.Notification;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class NotificationService {
    @PersistenceContext(unitName = "PU")
    EntityManager em;

    public List<Notification> getAllNotifications(){
        List<Notification> notifications = em.createQuery("select n from Notification n",Notification.class).getResultList();
        return notifications;
    }
}
