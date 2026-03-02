package tn.SoftCare.Notification_Service.dto;

import org.springframework.data.annotation.Id;
import java.time.LocalDateTime;

public class AlertNotificationDTO {

    @Id
    private String id;
    private String hospitalizationId;
    private String vitalSignId;
    private String alertType;
    private String alertLevel;
    private String message;
    private LocalDateTime triggeredAt;
    private boolean isAcknowledged;

    // --- GETTERS & SETTERS (La garantie que Java trouvera vos méthodes !) ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getHospitalizationId() { return hospitalizationId; }
    public void setHospitalizationId(String hospitalizationId) { this.hospitalizationId = hospitalizationId; }

    public String getVitalSignId() { return vitalSignId; }
    public void setVitalSignId(String vitalSignId) { this.vitalSignId = vitalSignId; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public String getAlertLevel() { return alertLevel; }
    public void setAlertLevel(String alertLevel) { this.alertLevel = alertLevel; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }

    public boolean isAcknowledged() { return isAcknowledged; }
    public void setAcknowledged(boolean acknowledged) { isAcknowledged = acknowledged; }
}