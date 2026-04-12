package tn.SoftCare.Rendezvous_Service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {


    List<Appointment> findByNomPatient(String nomPatient);

    List<Appointment> findByStatut(String statut);

    List<Appointment> findByUserIdOrderByDateRendezVousDesc(Long userId);

    boolean existsByDateRendezVous(LocalDateTime dateRendezVous);
}