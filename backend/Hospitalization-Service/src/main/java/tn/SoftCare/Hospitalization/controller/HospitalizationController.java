package tn.SoftCare.Hospitalization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    }
}