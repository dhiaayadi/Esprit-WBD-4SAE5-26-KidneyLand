package tn.softcare.treatmentmanagementservice.Repository;


import tn.softcare.treatmentmanagementservice.Entity.Treatment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentRepository extends JpaRepository<Treatment, Long>{

    List<Treatment> findByPatientId(String patientId);

    Optional<Treatment> findByAccessUrlToken(String token);

    // Prevents duplicate medications
    List<Treatment> findByPatientIdAndStatus(String patientId, String status);

    // For the Automated Cron Job to quickly find expiring treatments
    List<Treatment> findByStatus(String status);
}