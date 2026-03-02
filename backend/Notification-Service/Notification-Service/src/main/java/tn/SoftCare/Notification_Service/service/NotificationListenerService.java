package tn.SoftCare.Notification_Service.service;

import ch.qos.logback.classic.pattern.MessageConverter;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import tn.SoftCare.Notification_Service.dto.AlertNotificationDTO;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationListenerService {

    // On stocke les notifications en mémoire (ou en base de données si vous préférez)
    private final List<AlertNotificationDTO> recentNotifications = new ArrayList<>();

    @RabbitListener(queues = "clinical.alerts.queue")
    public void receiveAlert(AlertNotificationDTO alert) {
        System.out.println("🚨 [NOTIFICATION-SERVICE] URGENCE REÇUE : " + alert.getMessage());

        // Ici, en réalité, on appellerait une API d'envoi de SMS (Twilio) ou un serveur Mail
        recentNotifications.add(0, alert); // Ajout au début de la liste
    }

    public List<AlertNotificationDTO> getRecentNotifications() {
        return recentNotifications;
    }

}