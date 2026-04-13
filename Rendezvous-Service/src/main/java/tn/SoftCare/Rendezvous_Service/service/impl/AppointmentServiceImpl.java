package tn.SoftCare.Rendezvous_Service.service.impl;

import org.springframework.scheduling.annotation.Async; // IMPORT POUR L'ASYNCHRONE
import org.springframework.stereotype.Service;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.repository.AppointmentRepository;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;

import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Async
    public void envoyerNotificationAsync(String nomPatient) {
        try {
            // On simule un délai (ex: envoi d'un mail ou SMS via un service tiers)
            Thread.sleep(4000);
            System.out.println(">>> [EVENT ASYNCHRONE] : Confirmation envoyée avec succès à " + nomPatient);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public Appointment addAppointment(Appointment appointment) {
        if (appointmentRepository.existsByDateRendezVous(appointment.getDateRendezVous())) {
            throw new RuntimeException("Erreur : Ce créneau horaire est déjà réservé !");
        }

        Appointment saved = appointmentRepository.save(appointment);

        // On déclenche l'appel asynchrone ici
        envoyerNotificationAsync(saved.getNomPatient());

        return saved;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public List<Appointment> getAppointmentsForUser(Long userId) {
        return appointmentRepository.findByUserIdOrderByDateRendezVousDesc(userId);
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID : " + id));
    }

    @Override
    public Appointment updateAppointment(Long id, Appointment newAppointmentData) {
        Appointment existingAppointment = getAppointmentById(id);

        existingAppointment.setDateRendezVous(newAppointmentData.getDateRendezVous());
        existingAppointment.setNomPatient(newAppointmentData.getNomPatient());
        existingAppointment.setContact(newAppointmentData.getContact());
        existingAppointment.setType(newAppointmentData.getType());
        existingAppointment.setStatut(newAppointmentData.getStatut());
        if (newAppointmentData.getPatientId() != null) {
            existingAppointment.setPatientId(newAppointmentData.getPatientId());
        }
        if (newAppointmentData.getUserId() != null) {
            existingAppointment.setUserId(newAppointmentData.getUserId());
        }

        return appointmentRepository.save(existingAppointment);
    }

    @Override
    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Impossible de supprimer : ID introuvable");
        }
        appointmentRepository.deleteById(id);
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(String nomPatient) {
        return appointmentRepository.findByNomPatient(nomPatient);
    }

    @Override
    public List<Appointment> getAppointmentsByStatut(String statut) {
        return appointmentRepository.findByStatut(statut);
    }
}