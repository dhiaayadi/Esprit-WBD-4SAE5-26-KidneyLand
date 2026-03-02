package tn.SoftCare.Clinical.Monitoring.repository;

import tn.SoftCare.Clinical.Monitoring.model.VitalSign;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface VitalSignRepository extends MongoRepository<VitalSign, String> {
    List<VitalSign> findByPatientId(String patientId);
    List<VitalSign> findByHospitalizationId(String hospitalizationId);

}
