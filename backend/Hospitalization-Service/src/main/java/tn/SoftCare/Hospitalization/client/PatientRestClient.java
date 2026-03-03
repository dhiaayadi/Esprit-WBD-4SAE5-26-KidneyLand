package tn.SoftCare.Hospitalization.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.SoftCare.Hospitalization.dto.PatientDTO;

// "name" DOIT être exactement le nom du service patient tel qu'il est enregistré dans Eureka (spring.application.name)
@FeignClient(name = "patient-service")
public interface PatientRestClient {

    // On recopie exactement la même signature (URL et méthode) que dans le PatientController
    @GetMapping("/api/patients/{id}")
    PatientDTO getPatientById(@PathVariable("id") Long id);
}