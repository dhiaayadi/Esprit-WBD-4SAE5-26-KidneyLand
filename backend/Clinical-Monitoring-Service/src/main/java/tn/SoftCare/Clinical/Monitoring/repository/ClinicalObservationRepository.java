package tn.SoftCare.Clinical.Monitoring.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.SoftCare.Clinical.Monitoring.model.ClinicalObservation;

import java.util.List;

public interface ClinicalObservationRepository extends MongoRepository<ClinicalObservation, String> {
    List<ClinicalObservation> findByHospitalizationId(String hospitalizationId);
}
