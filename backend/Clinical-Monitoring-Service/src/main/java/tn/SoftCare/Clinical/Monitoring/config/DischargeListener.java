package tn.SoftCare.Clinical.Monitoring.config;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DischargeListener {

    @RabbitListener(queues = "patient_discharge_queue")
    public void handlePatientDischarge(String hospitalizationId) {
        System.out.println("🚨 ALERTE REÇUE : Le patient lié à l'hospitalisation " + hospitalizationId + " est sorti.");

        // Ici, vous mettrez la logique pour arrêter le monitoring clinique
        // Exemple : monitoringRepository.updateStatusToInactive(hospitalizationId);
    }
}