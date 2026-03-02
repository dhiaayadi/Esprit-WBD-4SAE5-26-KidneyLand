    package tn.SoftCare.Clinical.Monitoring.service;

    import com.mongodb.client.result.UpdateResult;
    import lombok.RequiredArgsConstructor;
    import org.springframework.beans.factory.annotation.Autowired;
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

    import java.time.LocalDateTime;
    import java.util.List;
    import java.util.UUID;

    @Service
    @RequiredArgsConstructor
    public class ClinicalService {
        @Autowired
        private  VitalSignRepository vitalRepository;
        @Autowired
        private  ClinicalAlertRepository alertRepository;
        @Autowired
        private  ClinicalObservationRepository observationRepository;
        @Autowired
        private RabbitTemplate rabbitTemplate;
        @Autowired
        private MongoTemplate mongoTemplate;

        public void acknowledgeEverything() {
            // 1. Définir le filtre (toutes les alertes non lues)
            Query query = new Query(Criteria.where("isAcknowledged").is(false));

            // 2. Définir la modification (isAcknowledged -> true)
            // C'est ici que l'erreur "cannot be instantiated" disparaît
            Update update = new Update().set("isAcknowledged", true);

            // 3. Exécuter la mise à jour massive sur la collection
            UpdateResult result = mongoTemplate.updateMulti(query, update, ClinicalAlert.class);

            System.out.println("✅ " + result.getModifiedCount() + " alertes ont été archivées en base.");
        }
        public VitalSign recordVitals(VitalSign vitals) {
            vitals.setRecordedAt(LocalDateTime.now());

            // 🌟 CORRECTION 1 : On sauvegarde D'ABORD pour que MongoDB génère un ID
            VitalSign savedVitals = vitalRepository.save(vitals);

            // 🌟 On utilise 'savedVitals' qui contient maintenant le bon ID
            if (savedVitals.getSystolicPressure() > 140 || savedVitals.getSystolicPressure() < 90) {
                createAlert(savedVitals, "ABNORMAL_BP", "WARNING", "Systolic BP out of range: " + savedVitals.getSystolicPressure());
            }
            if (savedVitals.getHeartRate() > 100 || savedVitals.getHeartRate() < 60) {
                createAlert(savedVitals, "ABNORMAL_HR", "WARNING", "Heart Rate abnormal: " + savedVitals.getHeartRate());
            }
            if (savedVitals.getTemperature() > 40) {
                createAlert(savedVitals, "ABNORMAL_T", "WARNING", "High Fever Detected: " + savedVitals.getTemperature());
            }

            return savedVitals;
        }

        private void createAlert(VitalSign vitals, String type, String level, String message) {
            ClinicalAlert alert = new ClinicalAlert();
            alert.setId(UUID.randomUUID().toString());
            alert.setHospitalizationId(vitals.getHospitalizationId());
            alert.setVitalSignId(vitals.getId());
            alert.setAlertType(type);
            alert.setAlertLevel(level);
            alert.setMessage(message);
            alert.setTriggeredAt(LocalDateTime.now());
            alert.setAcknowledged(false);
            alertRepository.save(alert);
            // 2. 🌟 NOUVEAU : On diffuse l'alerte via RabbitMQ pour les autres services
            String routingKey = "vitals.alert." + level.toLowerCase(); // ex: vitals.alert.warning
            rabbitTemplate.convertAndSend("hospital.exchange", routingKey, alert);

            System.out.println("📢 Alerte envoyée à RabbitMQ : " + message);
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
            return alertRepository.save(alert);
        }
        
    }