package tn.SoftCare.Hospitalization.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Hospitalization.model.HospitalizationRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalizationRecordRepository extends JpaRepository<HospitalizationRecord, String> {

    // Cherche tous les dossiers d'un patient
    List<HospitalizationRecord> findByPatientId(String patientId);

    // Cherche le dossier actif (Admitted) d'un patient (first if duplicates exist — avoids NonUniqueResultException)
    Optional<HospitalizationRecord> findFirstByPatientIdAndStatusIgnoreCaseOrderByAdmissionDateDesc(
            String patientId, String status);

    // 🌟 MAGIQUE : Vérifie si un lit spécifique dans un département spécifique est déjà occupé !
    boolean existsByDepartmentNameAndBedNumberAndStatusIgnoreCase(String departmentName, String bedNumber, String status);

    // Cherche tous les patients admis dans un département
    List<HospitalizationRecord> findByDepartmentNameAndStatusIgnoreCase(String departmentName, String status);

    // Pour les séjours prolongés
    List<HospitalizationRecord> findByAdmissionDateBeforeAndStatusIgnoreCase(LocalDateTime date, String status);
}