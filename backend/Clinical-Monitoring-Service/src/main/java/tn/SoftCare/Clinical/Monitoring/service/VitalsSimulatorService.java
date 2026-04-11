package tn.SoftCare.Clinical.Monitoring.service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalAlert;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalAlertRepository;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VitalsSimulatorService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ClinicalAlertRepository alertRepository; // 🌟 AJOUT : Pour persister l'alerte

    private final Random random = new Random();
    private final Set<String> activeMonitors = ConcurrentHashMap.newKeySet();

    public void addPatientToMonitor(String hospitalizationId) {
        activeMonitors.add(hospitalizationId);
    }

    //@Scheduled(fixedRate = 3000)
    public void simulateVitals() {
        for (String targetHospitalizationId : activeMonitors) {

            // --- LOGIQUE DE GÉNÉRATION (85% normal, 15% critique) ---
            boolean isCritical = random.nextDouble() < 0.15;
            int heartRate, systolic, diastolic, oxygenLevel;
            double temperature;
            String alertReason = "";

            if (isCritical) {
                // Scénario de crise
                heartRate = 130 + random.nextInt(40);
                temperature = 39.5 + random.nextDouble();
                systolic = 170 + random.nextInt(30);
                diastolic = 100 + random.nextInt(20);
                oxygenLevel = 85 + random.nextInt(5);
                alertReason = "CRITICAL: Tachycardia and Low SpO2";
            } else {
                // Valeurs normales
                heartRate = 60 + random.nextInt(30);
                temperature = 36.5 + random.nextDouble();
                systolic = 110 + random.nextInt(20);
                diastolic = 70 + random.nextInt(15);
                oxygenLevel = 96 + random.nextInt(4);
            }

            // --- 🚨 SAUVEGARDE DE L'ALERTE EN BASE (Pour le bouton SCAN) ---
            if (isCritical) {
                ClinicalAlert alert = new ClinicalAlert();
                alert.setId(UUID.randomUUID().toString());
                alert.setHospitalizationId(targetHospitalizationId);
                alert.setAlertType("VITAL_SIGNS_DETERIORATION");
                alert.setAlertLevel("CRITICAL");
                alert.setMessage(alertReason);
                alert.setTriggeredAt(LocalDateTime.now());
                alert.setAcknowledged(false);

                // C'est cette ligne qui permet au Scan de renvoyer le patient !
                alertRepository.save(alert);

                // Envoi RabbitMQ (pour les notifications temps réel)
                rabbitTemplate.convertAndSend("hospital.exchange", "vitals.alert.critical", alert);
                System.out.println("🚨 Alerte persistée et envoyée : " + alertReason);
            }

            // --- ENVOI WEBSOCKET ---
            String tempFormatted = String.format(Locale.US, "%.1f", temperature);
            String payload = String.format(
                    "{\"heartRate\": %d, \"temperature\": %s, \"systolicPressure\": %d, \"diastolicPressure\": %d, \"oxygenLevel\": %d, \"isCritical\": %b}",
                    heartRate, tempFormatted, systolic, diastolic, oxygenLevel, isCritical
            );
            messagingTemplate.convertAndSend("/topic/vitals/" + targetHospitalizationId, payload);
        }
    }
}