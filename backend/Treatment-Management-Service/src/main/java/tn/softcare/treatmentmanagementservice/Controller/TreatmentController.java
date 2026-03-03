package tn.softcare.treatmentmanagementservice.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.softcare.treatmentmanagementservice.Entity.Treatment;
import tn.softcare.treatmentmanagementservice.Service.TreatmentService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/treatments")
public class TreatmentController {

    @Autowired
    private TreatmentService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Treatment treatment) {
        try {
            Treatment saved = service.createTreatment(treatment);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException | IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Treatment>> getAll() {
        return ResponseEntity.ok(service.getAllTreatments());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Treatment>> getByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(service.getPatientTreatments(patientId));
    }

    @GetMapping("/token/{token}")
    public ResponseEntity<Treatment> getByToken(@PathVariable String token) {
        Treatment t = service.getByToken(token);
        return t != null ? ResponseEntity.ok(t) : ResponseEntity.notFound().build();
    }

    // FIX: Changed @PathVariable String id to @PathVariable Long id
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Treatment updated) {
        try {
            Treatment t = service.updateTreatment(id, updated);
            return t != null ? ResponseEntity.ok(t) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    // FIX: Changed @PathVariable String id to @PathVariable Long id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTreatment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportAllTreatmentsToPdf() {
        try {
            byte[] pdfBytes = service.generateAllTreatmentsPdf();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "All_Treatments_Report.pdf");
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}