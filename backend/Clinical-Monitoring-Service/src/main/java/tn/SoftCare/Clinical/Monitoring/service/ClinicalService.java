package tn.SoftCare.Clinical.Monitoring.service;

import com.mongodb.client.result.UpdateResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import tn.SoftCare.Clinical.Monitoring.model.VitalSign;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalAlert;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalObservation;
import tn.SoftCare.Clinical.Monitoring.repository.VitalSignRepository;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalAlertRepository;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalObservationRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import tn.SoftCare.Clinical.Monitoring.client.HospitalizationClient;
import tn.SoftCare.Clinical.Monitoring.dto.HospitalizationDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor // Gère l'injection automatiquement pour toutes les variables "private final"
public class ClinicalService {

    private final VitalSignRepository vitalRepository;
    private final ClinicalAlertRepository alertRepository;
    private final ClinicalObservationRepository observationRepository;
    private final RabbitTemplate rabbitTemplate;
    private final MongoTemplate mongoTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    // 🌟 AJOUTEZ "private final" ICI pour que le client soit injecté
    private final HospitalizationClient hospitalizationClient;

    public void acknowledgeEverything() {
        Query query = new Query(Criteria.where("isAcknowledged").is(false));
        Update update = new Update().set("isAcknowledged", true);
        UpdateResult result = mongoTemplate.updateMulti(query, update, ClinicalAlert.class);
        System.out.println("✅ " + result.getModifiedCount() + " alertes ont été archivées en base.");

        // Optionnel: dire au frontend de vider la cloche de tout le monde
        // messagingTemplate.convertAndSend("/topic/doctor-alerts/clear-all", "ALL_CLEARED");
    }

    public VitalSign recordVitals(VitalSign vitals) {
        vitals.setRecordedAt(LocalDateTime.now());
        VitalSign savedVitals = vitalRepository.save(vitals);

        // --- GESTION DES ALERTES ---
        if (savedVitals.getSystolicPressure() > 140 || savedVitals.getSystolicPressure() < 90) {
            createAlert(savedVitals, "ABNORMAL_BP", "WARNING", "Systolic BP out of range: " + savedVitals.getSystolicPressure());
        }
        if (savedVitals.getHeartRate() > 100 || savedVitals.getHeartRate() < 60) {
            createAlert(savedVitals, "ABNORMAL_HR", "WARNING", "Heart Rate abnormal: " + savedVitals.getHeartRate());
        }
        if (savedVitals.getTemperature() > 38.5) { // J'ai ajusté à 38.5 (40 c'est très tard pour une alerte !)
            createAlert(savedVitals, "ABNORMAL_T", "WARNING", "High Fever Detected: " + savedVitals.getTemperature());
        }
        if (savedVitals.getOxygenLevel() < 95) {
            createAlert(savedVitals, "ABNORMAL_SPO2", "CRITICAL", "Low Oxygen Level: " + savedVitals.getOxygenLevel() + "%");
        }

        // --- ENVOI DES CONSTANTES POUR LES COURBES DE L'INFIRMIÈRE ---
        String tempFormatted = String.format(java.util.Locale.US, "%.1f", savedVitals.getTemperature());
        String payload = String.format(
                "{\"heartRate\": %d, \"temperature\": %s, \"systolicPressure\": %d, \"diastolicPressure\": %d, \"oxygenLevel\": %d}",
                (int) savedVitals.getHeartRate(),
                tempFormatted,
                (int) savedVitals.getSystolicPressure(),
                (int) savedVitals.getDiastolicPressure(),
                savedVitals.getOxygenLevel()
        );

        messagingTemplate.convertAndSend("/topic/vitals/" + savedVitals.getHospitalizationId(), payload);

        return savedVitals;
    }

    private void createAlert(VitalSign vitals, String type, String level, String message) {
        ClinicalAlert alert = new ClinicalAlert();
        alert.setId(UUID.randomUUID().toString());
        alert.setHospitalizationId(vitals.getHospitalizationId());
        alert.setVitalSignId(vitals.getId());

        try {
            HospitalizationDTO hospInfo = hospitalizationClient.getHospitalizationById(vitals.getHospitalizationId());

            alert.setPatientId(hospInfo.getPatientId());

            // 🌟 ON PREND LE NOM ICI
            alert.setDepartment(hospInfo.getDepartmentName() != null ? hospInfo.getDepartmentName() : "Unknown Dept");

            alert.setRoomNumber(hospInfo.getBedNumber());

        } catch (Exception e) {
            System.err.println("Impossible de joindre le service Hospitalization: " + e.getMessage());
            alert.setPatientId("UNKNOWN");
            alert.setDepartment("UNKNOWN");
            alert.setRoomNumber("UNKNOWN");
        }

        alert.setAlertType(type);
        alert.setAlertLevel(level);
        alert.setMessage(message);
        alert.setTriggeredAt(LocalDateTime.now());
        alert.setAcknowledged(false);

        ClinicalAlert savedAlert = alertRepository.save(alert);

        // Envoi au WebSocket pour la cloche du docteur
        messagingTemplate.convertAndSend("/topic/doctor-alerts", savedAlert);

        // Envoi à RabbitMQ
        String routingKey = "vitals.alert." + level.toLowerCase();
        rabbitTemplate.convertAndSend("hospital.exchange", routingKey, savedAlert);
    }
    public ClinicalObservation addObservation(ClinicalObservation obs) {
        obs.setObservationDate(LocalDateTime.now());
        return observationRepository.save(obs);
    }

    public List<ClinicalAlert> getActiveAlerts() {
        return alertRepository.findByIsAcknowledgedFalse();
    }

    public List<VitalSign> getVitalsByHospitalization(String hospitalizationId) {
        return vitalRepository.findByHospitalizationId(hospitalizationId);
    }

    public List<ClinicalObservation> getObservationsByHospitalization(String hospitalizationId) {
        return observationRepository.findByHospitalizationId(hospitalizationId);
    }

    public ClinicalAlert acknowledgeAlert(String alertId) {
        ClinicalAlert alert = alertRepository.findById(alertId).orElseThrow();
        alert.setAcknowledged(true);
        // Optionnel : enregistrer la date d'acquittement
        // alert.setAcknowledgedAt(LocalDateTime.now());

        ClinicalAlert savedAlert = alertRepository.save(alert);

        // 🌟 NOUVEAU : On informe les autres interfaces que l'alerte a été traitée
        // pour décrémenter leur cloche de notification !
        messagingTemplate.convertAndSend("/topic/doctor-alerts/updates", savedAlert);

        return savedAlert;
    }
}