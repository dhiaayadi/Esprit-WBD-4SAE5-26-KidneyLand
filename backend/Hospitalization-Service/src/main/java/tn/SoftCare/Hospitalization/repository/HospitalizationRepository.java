package tn.SoftCare.Hospitalization.repository;
<<<<<<< HEAD

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Hospitalization.entity.HospitalizationRecord;

@Repository
public interface HospitalizationRepository extends JpaRepository<HospitalizationRecord, Long> {
}
=======
import org.springframework.data.jpa.repository.JpaRepository;
import tn.SoftCare.Hospitalization.model.Hospitalization;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HospitalizationRepository extends JpaRepository<Hospitalization, String> {

    List<Hospitalization> findByAdmissionDateBeforeAndStatusIgnoreCase(
            LocalDateTime date, String status);

    List<Hospitalization> findByDepartmentIdAndStatus(String departmentId, String status);

    List<Hospitalization> findByStatus(String status);

    List<Hospitalization> findByPatientId(String patientId);

    Optional<Hospitalization> findByPatientIdAndStatus(String patientId, String status);

    Optional<Hospitalization> findByPatientIdAndStatusIgnoreCase(String patientId, String status);
}
>>>>>>> origin/Hospitalization
