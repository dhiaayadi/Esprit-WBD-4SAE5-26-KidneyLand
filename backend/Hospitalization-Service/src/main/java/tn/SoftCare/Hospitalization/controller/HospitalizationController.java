package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Hospitalization.dto.ClinicalTimelineEventDTO;
import tn.SoftCare.Hospitalization.dto.HospitalizationDTO;
import tn.SoftCare.Hospitalization.dto.HospitalizationStats;
import tn.SoftCare.Hospitalization.model.Department;
import tn.SoftCare.Hospitalization.model.Hospitalization;
import tn.SoftCare.Hospitalization.service.HospitalizationService;

import java.util.List;

@RestController
@RequestMapping("/hospitalizations")
@RequiredArgsConstructor
public class HospitalizationController {
    @Autowired
    private HospitalizationService service;

    /* =======================================================
       🏥 ADMISSION & DISCHARGE
    ======================================================= */

    // FR7.1: Register admission
    @PostMapping("/admit")
    public ResponseEntity<Hospitalization> admitPatient(
            @RequestBody Hospitalization hospitalization) {
        return ResponseEntity.ok(service.admitPatient(hospitalization));
    }

    // FR7.2 & FR7.4: Discharge patient & calculate stay
    @PutMapping("/{id}/discharge")
    public ResponseEntity<Hospitalization> dischargePatient(
            @PathVariable String id) {
        return ResponseEntity.ok(service.dischargePatient(id));
    }

    /* =======================================================
       📋 CONSULTATION
    ======================================================= */

    // FR7.5: Consult history
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Hospitalization>> getPatientHistory(
            @PathVariable String patientId) {
        return ResponseEntity.ok(service.getByPatientId(patientId));
    }

    // Get active hospitalization
    @GetMapping("/patient/{patientId}/active")
    public ResponseEntity<Hospitalization> getActiveHospitalization(
            @PathVariable String patientId) {
        return service.getActiveByPatientId(patientId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get all hospitalizations
    @GetMapping
    public ResponseEntity<List<Hospitalization>> getAllHospitalizations() {
        return ResponseEntity.ok(service.getAllHospitalizations());
    }

    // Get hospitalization by ID (DTO)
    @GetMapping("/{id}")
    public ResponseEntity<HospitalizationDTO> getHospitalizationById(
            @PathVariable String id) {
        return ResponseEntity.ok(service.getHospitalizationDTO(id));
    }

    /* =======================================================
       ✏️ UPDATE & DELETE
    ======================================================= */

    // Update hospitalization
    @PutMapping("/{id}")
    public ResponseEntity<Hospitalization> updateHospitalization(
            @PathVariable String id,
            @RequestBody Hospitalization hospitalization) {
        return ResponseEntity.ok(
                service.updateHospitalization(id, hospitalization));
    }

    // Delete hospitalization
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospitalization(
            @PathVariable String id) {
        service.deleteHospitalization(id);
        return ResponseEntity.noContent().build();
    }

    /* =======================================================
       📊 STATISTICS & SEARCH
    ======================================================= */

    // Get statistics
    @GetMapping("/stats")
    public ResponseEntity<HospitalizationStats> getHospitalizationStats() {
        return ResponseEntity.ok(service.getStatistics());
    }

    // Search and sort hospitalizations
    @GetMapping("/search")
    public ResponseEntity<List<Hospitalization>> searchHospitalizations(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "admissionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(
                service.searchAndSortHospitalizations(
                        patientId, departmentId, status, sortBy, sortDir));
    }

    // Get prolonged stays (> 10 days)
    @GetMapping("/prolonged-stays")
    public ResponseEntity<List<Hospitalization>> getProlongedStays() {
        return ResponseEntity.ok(service.getProlongedStays());
    }

    /* =======================================================
       🛏 BED MANAGEMENT
    ======================================================= */

    // Get available beds in a department
    @GetMapping("/departments/{departmentId}/available-beds")
    public ResponseEntity<List<Department.Bed>> getAvailableBeds(
            @PathVariable String departmentId) {
        return ResponseEntity.ok(
                service.findAvailableBedsInDepartment(departmentId));
    }

    // Transfer patient to another bed or department
    @PutMapping("/{id}/transfer")
    public ResponseEntity<Hospitalization> transferBed(
            @PathVariable String id,
            @RequestParam String targetDepartmentId,
            @RequestParam String targetBedNumber) {

        return ResponseEntity.ok(
                service.transferPatientBed(
                        id, targetDepartmentId, targetBedNumber));
    }

    /* =======================================================
       📅 CLINICAL TIMELINE
    ======================================================= */

    // Get hospitalization timeline
    @GetMapping("/{id}/timeline")
    public ResponseEntity<List<ClinicalTimelineEventDTO>> getHospitalizationTimeline(
            @PathVariable String id) {
        return ResponseEntity.ok(service.getTimeline(id));
    }
}