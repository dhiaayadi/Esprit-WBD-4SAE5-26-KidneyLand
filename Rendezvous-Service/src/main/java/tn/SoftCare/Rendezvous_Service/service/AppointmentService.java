package tn.SoftCare.Rendezvous_Service.service;

import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import java.util.List;

public interface AppointmentService {

    // CRUD de base
    Appointment addAppointment(Appointment appointment);
    List<Appointment> getAllAppointments();

    List<Appointment> getAppointmentsForUser(Long userId);
    Appointment getAppointmentById(Long id);
    Appointment updateAppointment(Long id, Appointment appointment);
    void deleteAppointment(Long id);
    void envoyerNotificationAsync(String nomPatient);

    // Fonctionnalités Avancées (Recherche)
    List<Appointment> getAppointmentsByPatient(String nomPatient);
    List<Appointment> getAppointmentsByStatut(String statut);
}