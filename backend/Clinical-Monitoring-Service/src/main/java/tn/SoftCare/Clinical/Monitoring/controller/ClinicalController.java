package tn.SoftCare.Clinical.Monitoring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Clinical.Monitoring.dto.PatientAlertCount;
import tn.SoftCare.Clinical.Monitoring.model.VitalSign;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalObservation;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalAlert;
import tn.SoftCare.Clinical.Monitoring.repository.ClinicalAlertRepository;
import tn.SoftCare.Clinical.Monitoring.service.ClinicalService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/clinical-monitoring")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ClinicalController {
    @Autowired
    private  ClinicalService service;
    @Autowired
    private ClinicalAlertRepository clinicalAlertRepository;

    // FR8.1: Record Vitals (automatically checks thresholds)
    @PostMapping("/vitals")
    public ResponseEntity<VitalSign> recordVitals(@RequestBody VitalSign vitals) {
        return ResponseEntity.ok(service.recordVitals(vitals));
    }

    // FR8.3: Add Observation (Note)
    @PostMapping("/observations")
    public ResponseEntity<ClinicalObservation> addObservation(@RequestBody ClinicalObservation observation) {
        return ResponseEntity.ok(service.addObservation(observation));
    }

    // FR8.5: Get alerts
    @GetMapping("/alerts")
    public ResponseEntity<List<ClinicalAlert>> getActiveAlerts() {
        return ResponseEntity.ok(service.getActiveAlerts());
    }

    // FR8.2: Get Vitals History for a specific stay
    @GetMapping("/vitals/hospitalization/{id}")
    public ResponseEntity<List<VitalSign>> getVitalsByHospitalization(@PathVariable String id) {
        return ResponseEntity.ok(service.getVitalsByHospitalization(id));
    }
    // Récupérer les observations d'un patient
    @GetMapping("/observations/hospitalization/{id}")
    public ResponseEntity<List<ClinicalObservation>> getObservationsByHospitalization(@PathVariable String id) {
        return ResponseEntity.ok(service.getObservationsByHospitalization(id));
    }

    // Marquer une alerte comme lue
    @PutMapping("/alerts/{id}/acknowledge")
    public ResponseEntity<ClinicalAlert> acknowledgeAlert(@PathVariable String id) {
        return ResponseEntity.ok(service.acknowledgeAlert(id));
    }
    @PutMapping("/hospitalization/{hospitalizationId}/acknowledge-all")
    public ResponseEntity<Long> acknowledgeAllAlerts(@PathVariable String hospitalizationId) {
        // Appelle la méthode @Update du repository
        long updatedCount = clinicalAlertRepository.acknowledgeAllActiveAlertsForPatient(hospitalizationId);
        return ResponseEntity.ok(updatedCount);
    }
    @GetMapping("/deteriorating")
    public ResponseEntity<List<PatientAlertCount>> getDeterioratingPatients(
            @RequestParam(defaultValue = "24") int hours,
            @RequestParam(defaultValue = "3") int minAlerts) {

        // On cherche les alertes depuis X heures
        LocalDateTime thresholdDate = LocalDateTime.now().minusHours(hours);
        List<PatientAlertCount> result = clinicalAlertRepository.findRapidlyDeterioratingPatients(thresholdDate, minAlerts);

        return ResponseEntity.ok(result);

    }
    @PutMapping("/acknowledge-all")
    public ResponseEntity<Void> acknowledgeAll() {
        service.acknowledgeEverything();
        return ResponseEntity.ok().build();
    }
}