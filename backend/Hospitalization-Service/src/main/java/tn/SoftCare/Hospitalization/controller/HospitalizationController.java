package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
<<<<<<< HEAD
import tn.SoftCare.Hospitalization.entity.HospitalizationRecord;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;
import tn.SoftCare.Hospitalization.service.HospitalizationService;

@RestController
@RequestMapping("/api/hospitalizations")
@RequiredArgsConstructor
public class HospitalizationController {

    private final HospitalizationService hospitalizationService;
    private final HospitalizationRepository repo; // Utilisé ici pour faire une sauvegarde rapide

    // 1. Créer une nouvelle hospitalisation
    @PostMapping
    public ResponseEntity<HospitalizationRecord> createHospitalization(@RequestBody HospitalizationRecord record) {
        // En vrai, on vérifierait ici si le patientId existe avant de sauvegarder !
        return ResponseEntity.ok(repo.save(record));
    }

    // 2. Tester la communication FEIGN (Récupérer l'hospitalisation + le patient)
    @GetMapping("/{id}/details")
    public ResponseEntity<String> getHospitalizationDetails(@PathVariable Long id) {
        String details = hospitalizationService.getHospitalizationDetails(id);
        return ResponseEntity.ok(details);
=======
import tn.SoftCare.Hospitalization.model.HospitalizationRecord;
import tn.SoftCare.Hospitalization.service.HospitalizationRecordService;

import java.util.List;

@RestController
@RequestMapping("/hospitalizations")
@RequiredArgsConstructor
public class HospitalizationController {

    private final HospitalizationRecordService service;

    /* =======================================================
       🏥 ADMISSION & DISCHARGE
    ======================================================= */

    @PostMapping("/admit")
    public ResponseEntity<HospitalizationRecord> admitPatient(@RequestBody HospitalizationRecord record) {
        return ResponseEntity.ok(service.admitPatient(record));
    }

    @PutMapping("/{id}/discharge")
    public ResponseEntity<HospitalizationRecord> dischargePatient(@PathVariable String id) {
        return ResponseEntity.ok(service.dischargePatient(id));
    }

    /* =======================================================
       🛏 TRANSFER
    ======================================================= */

    @PutMapping("/{id}/transfer")
    public ResponseEntity<HospitalizationRecord> transferBed(
            @PathVariable String id,
            @RequestParam String targetDepartment,
            @RequestParam String targetBedNumber) {
        return ResponseEntity.ok(service.transferPatientBed(id, targetDepartment, targetBedNumber));
    }

    /* =======================================================
       📋 LECTURE & RECHERCHE (CRUD de base)
    ======================================================= */

    @GetMapping
    public ResponseEntity<List<HospitalizationRecord>> getAllHospitalizations() {
        return ResponseEntity.ok(service.getAllHospitalizations()); // Assure-toi d'avoir cette méthode dans le service (repository.findAll())
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalizationRecord> getHospitalizationById(@PathVariable String id) {
        return ResponseEntity.ok(service.getHospitalizationById(id)); // Assure-toi d'avoir cette méthode (repository.findById(id))
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<HospitalizationRecord>> getPatientHistory(@PathVariable String patientId) {
        return ResponseEntity.ok(service.getByPatientId(patientId)); // repository.findByPatientId()
    }

    /* =======================================================
       🗑️ SUPPRESSION
    ======================================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospitalization(@PathVariable String id) {
        service.deleteHospitalization(id);
        return ResponseEntity.noContent().build();
>>>>>>> origin/Hospitalization
    }
}