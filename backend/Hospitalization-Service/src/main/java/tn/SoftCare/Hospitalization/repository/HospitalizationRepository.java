package tn.SoftCare.Hospitalization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Hospitalization.model.Hospitalization;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalizationRepository extends JpaRepository<Hospitalization, String> {

    List<Hospitalization> findByPatientId(String patientId);

    Optional<Hospitalization> findByPatientIdAndStatus(String patientId, String status);

    Optional<Hospitalization> findByPatientIdAndStatusIgnoreCase(String patientId, String status);

    List<Hospitalization> findByDepartmentIdAndStatus(String departmentId, String status);

    // SÉJOURS PROLONGÉS
    List<Hospitalization> findByAdmissionDateBeforeAndStatusIgnoreCase(LocalDateTime date, String status);

    List<Hospitalization> findByStatus(String status);
}