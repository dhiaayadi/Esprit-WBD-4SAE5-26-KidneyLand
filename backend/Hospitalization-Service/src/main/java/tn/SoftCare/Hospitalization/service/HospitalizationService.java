package tn.SoftCare.Hospitalization.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.SoftCare.Hospitalization.client.PatientRestClient;
import tn.SoftCare.Hospitalization.dto.PatientDTO;
import tn.SoftCare.Hospitalization.entity.HospitalizationRecord;
import tn.SoftCare.Hospitalization.repository.HospitalizationRepository;

@Service
@RequiredArgsConstructor
public class HospitalizationService {

    private final HospitalizationRepository repo;
    private final PatientRestClient patientClient; // On injecte notre pont de communication

    // Exemple de méthode qui utilise Feign
    public String getHospitalizationDetails(Long hospId) {
        // 1. On cherche l'hospitalisation dans notre propre base MySQL
        HospitalizationRecord hosp = repo.findById(hospId)
                .orElseThrow(() -> new RuntimeException("Hospitalisation introuvable"));

        // 2. On appelle le microservice Patient via Feign
        PatientDTO patient = patientClient.getPatientById(hosp.getPatientId());

        // 3. On utilise les données combinées
        return "Le patient " + patient.getFirstName() + " " + patient.getLastName() +
                " est hospitalisé pour : " + hosp.getReason();
    }
}