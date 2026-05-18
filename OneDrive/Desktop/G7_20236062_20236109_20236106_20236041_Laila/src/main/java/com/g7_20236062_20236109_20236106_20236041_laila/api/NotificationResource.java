package com.g7_20236062_20236109_20236106_20236041_laila.api;

import com.g7_20236062_20236109_20236106_20236041_laila.DTO.Mapper;
import com.g7_20236062_20236109_20236106_20236041_laila.DTO.NotificationDTO;
import com.g7_20236062_20236109_20236106_20236041_laila.model.Notification;
import com.g7_20236062_20236109_20236106_20236041_laila.service.NotificationService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("notification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    @Inject
    NotificationService notificationService;

    @GET
    public Response getAllNotifications(){
        try {
        List<Notification> notifications = notificationService.getAllNotifications();
        List<NotificationDTO> dtos = notifications.stream()
                .map(Mapper::toNotificationDTO)
                .collect(Collectors.toList());
        Map<String,Object> response = new HashMap<>();
        response.put("data",dtos);
        return Response.status(Response.Status.OK).entity(response).build();

        } catch (Exception e) {
        Map<String,Object> response = new HashMap<>();
        response.put("error" , e.getMessage());
        return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

    }
}
