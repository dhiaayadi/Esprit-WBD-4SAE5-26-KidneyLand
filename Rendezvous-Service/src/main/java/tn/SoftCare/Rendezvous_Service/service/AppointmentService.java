package tn.SoftCare.Rendezvous_Service.service;

import tn.SoftCare.Rendezvous_Service.entity.Appointment;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;


public interface AppointmentService {
    Appointment createAppointment(Appointment appointment);
    List<Appointment> getAllAppointments();
    Optional<Appointment> getAppointmentById(Long id);
    Appointment updateAppointment(Long id, Appointment appointmentDetails);
    void deleteAppointment(Long id);
    Page<Appointment> getAppointmentsPaged(String search, Pageable pageable);
}