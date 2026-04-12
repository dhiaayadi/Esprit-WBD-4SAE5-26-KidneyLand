package tn.SoftCare.Patient_Service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Patient_Service.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    // Les méthodes findAll(), save(), deleteById() sont déjà incluses !
}