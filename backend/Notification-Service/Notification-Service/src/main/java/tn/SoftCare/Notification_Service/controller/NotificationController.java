package tn.SoftCare.Notification_Service.controller;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Notification_Service.service.NotificationListenerService;
import tn.SoftCare.Notification_Service.dto.AlertNotificationDTO;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200") // Autoriser Angular
public class NotificationController {

    private final NotificationListenerService notificationService;

    public NotificationController(NotificationListenerService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/recent")
    public List<AlertNotificationDTO> getRecent() {
        return notificationService.getRecentNotifications();
    }
}