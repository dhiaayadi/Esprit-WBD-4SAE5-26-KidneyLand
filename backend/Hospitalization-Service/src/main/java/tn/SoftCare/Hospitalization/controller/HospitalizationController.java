package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Hospitalization.model.HospitalizationRecord;
import tn.SoftCare.Hospitalization.service.HospitalizationRecordService;

import java.util.List;

@RestController
@RequestMapping("/hospitalizations")
@RequiredArgsConstructor
public class HospitalizationController {

    private final HospitalizationRecordService service;

    @PostMapping("/admit")
    public ResponseEntity<HospitalizationRecord> admitPatient(@RequestBody HospitalizationRecord record) {
        return ResponseEntity.ok(service.admitPatient(record));
    }

    @PutMapping("/{id}/discharge")
    public ResponseEntity<HospitalizationRecord> dischargePatient(@PathVariable String id) {
        return ResponseEntity.ok(service.dischargePatient(id));
    }

    @PutMapping("/{id}/transfer")
    public ResponseEntity<HospitalizationRecord> transferBed(
            @PathVariable String id,
            @RequestParam String targetDepartment,
            @RequestParam String targetBedNumber) {
        return ResponseEntity.ok(service.transferPatientBed(id, targetDepartment, targetBedNumber));
    }

    @GetMapping
    public ResponseEntity<List<HospitalizationRecord>> getAllHospitalizations() {
        return ResponseEntity.ok(service.getAllHospitalizations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalizationRecord> getHospitalizationById(@PathVariable String id) {
        return ResponseEntity.ok(service.getHospitalizationById(id));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<HospitalizationRecord>> getPatientHistory(@PathVariable String patientId) {
        return ResponseEntity.ok(service.getByPatientId(patientId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospitalization(@PathVariable String id) {
        service.deleteHospitalization(id);
        return ResponseEntity.noContent().build();
    }
}