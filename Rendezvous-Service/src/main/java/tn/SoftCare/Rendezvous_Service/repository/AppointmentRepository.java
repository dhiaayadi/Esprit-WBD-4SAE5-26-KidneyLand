package tn.SoftCare.Rendezvous_Service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;

import java.awt.print.Pageable;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Page<Appointment> findByPatientNameContainingIgnoreCaseOrCinContainingIgnoreCase(
            String patientName,
            String cin,
            Pageable pageable
    );
}