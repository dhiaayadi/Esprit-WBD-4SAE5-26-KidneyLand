package tn.SoftCare.Clinical.Monitoring;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import tn.SoftCare.Clinical.Monitoring.client.HospitalizationClient;
import tn.SoftCare.Clinical.Monitoring.dto.HospitalizationDTO;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalAlert;
import tn.SoftCare.Clinical.Monitoring.model.VitalSign;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalAlertRepository;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalObservationRepository;
import tn.SoftCare.Clinical.Monitoring.repository.VitalSignRepository;
import tn.SoftCare.Clinical.Monitoring.service.ClinicalService;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ClinicalServiceTest {

    // 1. On Mock TOUTES les dépendances (ton constructeur @RequiredArgsConstructor)
    @Mock private VitalSignRepository vitalRepository;
    @Mock private ClinicalAlertRepository alertRepository;
    @Mock private ClinicalObservationRepository observationRepository;
    @Mock private RabbitTemplate rabbitTemplate;
    @Mock private MongoTemplate mongoTemplate;
    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private HospitalizationClient hospitalizationClient;

    // 2. On injecte ces Mocks dans ton service
    @InjectMocks
    private ClinicalService clinicalService;

    private VitalSign normalVitals;
    private VitalSign criticalVitals;
    private HospitalizationDTO mockHospDto;

    @BeforeEach
    void setUp() {
        // Préparation d'une constante vitale NORMALE
        normalVitals = new VitalSign();
        normalVitals.setId("V-001");
        normalVitals.setHospitalizationId("HOSP-123");
        normalVitals.setHeartRate(75.0);
        normalVitals.setTemperature(37.2);
        normalVitals.setSystolicPressure(120.0);
        normalVitals.setDiastolicPressure(80.0);
        normalVitals.setOxygenLevel(98);

        // Préparation d'une constante vitale CRITIQUE (Temp > 38.5)
        criticalVitals = new VitalSign();
        criticalVitals.setId("V-002");
        criticalVitals.setHospitalizationId("HOSP-456");
        criticalVitals.setHeartRate(80.0);
        criticalVitals.setTemperature(39.5); // CRITIQUE !
        criticalVitals.setSystolicPressure(120.0);
        criticalVitals.setDiastolicPressure(80.0);
        criticalVitals.setOxygenLevel(98);

        // Préparation de la fausse réponse du microservice Hospitalization
        mockHospDto = new HospitalizationDTO();
        mockHospDto.setPatientId("PAT-999");
        mockHospDto.setDepartmentName("Cardiology");
        mockHospDto.setBedNumber("BED-01");
    }

    @Test
    void shouldSaveVitals_And_NotCreateAlert_WhenVitalsAreNormal() {
        // ARRANGE
        when(vitalRepository.save(any(VitalSign.class))).thenReturn(normalVitals);

        // ACT
        VitalSign result = clinicalService.recordVitals(normalVitals);

        // ASSERT
        assertNotNull(result.getRecordedAt(), "La date d'enregistrement doit être générée");

        // Vérifie qu'on a bien sauvegardé les constantes
        verify(vitalRepository, times(1)).save(normalVitals);

        // Vérifie qu'AUCUNE alerte n'a été créée
        verify(alertRepository, never()).save(any(ClinicalAlert.class));

        // Vérifie que les données ont bien été envoyées à l'infirmière via WebSocket
        verify(messagingTemplate, times(1))
                .convertAndSend(eq("/topic/vitals/HOSP-123"), anyString());
    }

    @Test
    void shouldCreateAlert_And_NotifyDoctor_WhenTemperatureIsHigh() {
        // ARRANGE
        when(vitalRepository.save(any(VitalSign.class))).thenReturn(criticalVitals);

        // On simule l'appel Feign vers l'autre microservice
        when(hospitalizationClient.getHospitalizationById("HOSP-456")).thenReturn(mockHospDto);

        // On capture l'alerte pour vérifier son contenu plus tard
        when(alertRepository.save(any(ClinicalAlert.class))).thenAnswer(i -> i.getArguments()[0]);

        // ACT
        clinicalService.recordVitals(criticalVitals);

        // ASSERT
        // 1. Vérifie qu'on a bien appelé le Client Feign pour récupérer le nom du département
        verify(hospitalizationClient, times(1)).getHospitalizationById("HOSP-456");

        // 2. Vérifie qu'une alerte a bien été sauvegardée avec ArgumentCaptor
        ArgumentCaptor<ClinicalAlert> alertCaptor = ArgumentCaptor.forClass(ClinicalAlert.class);
        verify(alertRepository, times(1)).save(alertCaptor.capture());

        ClinicalAlert savedAlert = alertCaptor.getValue();
        assertEquals("ABNORMAL_T", savedAlert.getAlertType());
        assertEquals("WARNING", savedAlert.getAlertLevel());
        assertEquals("Cardiology", savedAlert.getDepartment(), "Le nom du département doit venir du Feign Client");

        // 3. Vérifie que l'alerte a été poussée dans le WebSocket du docteur
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/doctor-alerts"), any(ClinicalAlert.class));

        // 4. Vérifie que RabbitMQ a bien reçu le message
        verify(rabbitTemplate, times(1)).convertAndSend(eq("hospital.exchange"), eq("vitals.alert.warning"), any(ClinicalAlert.class));
    }

    @Test
    void shouldAcknowledgeAlert_And_NotifyFrontendUpdates() {
        // ARRANGE
        ClinicalAlert mockAlert = new ClinicalAlert();
        mockAlert.setId("ALERT-1");
        mockAlert.setAcknowledged(false);

        when(alertRepository.findById("ALERT-1")).thenReturn(Optional.of(mockAlert));
        when(alertRepository.save(any(ClinicalAlert.class))).thenReturn(mockAlert);

        // ACT
        ClinicalAlert result = clinicalService.acknowledgeAlert("ALERT-1");

        // ASSERT
        assertTrue(result.isAcknowledged(), "L'alerte doit passer à true");
        verify(alertRepository, times(1)).save(mockAlert);

        // Vérifie qu'on prévient bien les autres interfaces de décrémenter la cloche
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/doctor-alerts/updates"), any(ClinicalAlert.class));
    }
}