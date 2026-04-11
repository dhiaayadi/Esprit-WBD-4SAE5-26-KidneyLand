package tn.SoftCare.Clinical.Monitoring.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.SoftCare.Clinical.Monitoring.dto.HospitalizationDTO;

// Remplacez 'hospitalization-service' par le nom exact de votre microservice dans Eureka,
// ou utilisez url = "http://localhost:808X" si vous n'avez pas d'Eureka.
@FeignClient(name = "hospitalization-service")
public interface HospitalizationClient {

    @GetMapping("/hospitalizations/{id}") // Path complet ici
    HospitalizationDTO getHospitalizationById(@PathVariable("id") String id);
}