package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.model.Report; // NOUVEAU : Importation du modèle Report
import tn.SoftCare.Hospitalization.service.HospitalizationService;
import tn.SoftCare.Hospitalization.dto.HospitalizationStats;

import java.util.List;

@RestController
@RequestMapping("/hospitalizations")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor // Remplace les @Autowired
public class HospitalizationController {

    // Le 'final' est obligatoire pour que @RequiredArgsConstructor fonctionne
    private final HospitalizationService service;

    // FR7.1: Register admission
    @PostMapping("/admit")
    public ResponseEntity<Hospitalization> admitPatient(@RequestBody Hospitalization hospitalization) {
        return ResponseEntity.ok(service.admitPatient(hospitalization));
    }

    // FR7.2 & FR7.4: Discharge patient & calculate stay
    @PutMapping("/{id}/discharge")
    public ResponseEntity<Hospitalization> dischargePatient(@PathVariable String id) {
        return ResponseEntity.ok(service.dischargePatient(id));
    }

    // FR7.6: Add a medical report
    @PostMapping("/{id}/reports")
    public ResponseEntity<Hospitalization> addReport(@PathVariable String id, @RequestBody Report report) { // CORRIGÉ ICI
        return ResponseEntity.ok(service.addReport(id, report));
    }

    // FR7.5: Consult history (Active & Past)
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Hospitalization>> getPatientHistory(@PathVariable String patientId) {
        return ResponseEntity.ok(service.getByPatientId(patientId));
    }

    @GetMapping
    public ResponseEntity<List<Hospitalization>> getAllHospitalizations() {
        return ResponseEntity.ok(service.getAllHospitalizations());
    }

    // Get Active Hospitalization (useful for Clinical Monitoring)
    @GetMapping("/patient/{patientId}/active")
    public ResponseEntity<Hospitalization> getActiveHospitalization(@PathVariable String patientId) {
        return service.getActiveByPatientId(patientId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospitalization(@PathVariable String id) {
        service.deleteHospitalization(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Hospitalization> getHospitalizationById(@PathVariable String id) {
        return ResponseEntity.ok(service.getHospitalizationById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Hospitalization> updateHospitalization(@PathVariable String id, @RequestBody Hospitalization hospitalization) {
        return ResponseEntity.ok(service.updateHospitalization(id, hospitalization));
    }

    @PutMapping("/{id}/reports/{reportId}")
    public ResponseEntity<Hospitalization> updateReport(
            @PathVariable String id,
            @PathVariable String reportId,
            @RequestBody Report report) { // CORRIGÉ ICI
        return ResponseEntity.ok(service.updateReport(id, reportId, report));
    }

    @GetMapping("/stats")
    public ResponseEntity<HospitalizationStats> getHospitalizationStats() {
        return ResponseEntity.ok(service.getStatistics());
    }

    @GetMapping("/departments/{departmentId}/available-beds")
    public List<Department.Bed> getAvailableBeds(@PathVariable String departmentId) {
        return service.findAvailableBedsInDepartment(departmentId);
    }

    // 🌟 NOUVEAU : Récupérer les séjours prolongés (> 10 jours)
    @GetMapping("/prolonged-stays")
    public ResponseEntity<List<Hospitalization>> getProlongedStays() {
        return ResponseEntity.ok(service.getProlongedStays());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Hospitalization>> searchHospitalizations(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "admissionDate") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDir) {

        List<Hospitalization> results = service.searchAndSortHospitalizations(patientId, departmentId, status, sortBy, sortDir);
        return ResponseEntity.ok(results);
    }
}