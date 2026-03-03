package tn.SoftCare.Rendezvous_Service.service.impl;

import org.springframework.stereotype.Service;
import tn.SoftCare.Rendezvous_Service.entity.Appointment;
import tn.SoftCare.Rendezvous_Service.repository.AppointmentRepository;
import tn.SoftCare.Rendezvous_Service.service.AppointmentService;

import java.util.List;

@Service
// J'ai enlevé @RequiredArgsConstructor car il ne marchait pas chez toi
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;

    // --- AJOUT DU CONSTRUCTEUR MANUEL (Injection de dépendance) ---
    public AppointmentServiceImpl(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    // --------------------------------------------------------------

    @Override
    public Appointment addAppointment(Appointment appointment) {
        if (appointmentRepository.existsByDateRendezVous(appointment.getDateRendezVous())) {
            throw new RuntimeException("Erreur : Ce créneau horaire est déjà réservé !");
        }
        return appointmentRepository.save(appointment);
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID : " + id));
    }

    @Override
    public Appointment updateAppointment(Long id, Appointment newAppointmentData) {
        // On récupère l'existant
        Appointment existingAppointment = getAppointmentById(id);

        // On met à jour les champs
        existingAppointment.setDateRendezVous(newAppointmentData.getDateRendezVous());
        existingAppointment.setNomPatient(newAppointmentData.getNomPatient());
        existingAppointment.setContact(newAppointmentData.getContact());
        existingAppointment.setType(newAppointmentData.getType());
        existingAppointment.setStatut(newAppointmentData.getStatut());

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