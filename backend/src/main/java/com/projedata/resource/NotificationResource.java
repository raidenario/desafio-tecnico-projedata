package com.projedata.resource;

import com.projedata.dto.NotificationDTO;
import com.projedata.service.NotificationService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/api/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    @Inject
    NotificationService notificationService;

    @GET
    @Path("/low-stock")
    public List<NotificationDTO.LowStockResponse> getLowStock() {
        return notificationService.getLowStockNotifications();
    }
}
