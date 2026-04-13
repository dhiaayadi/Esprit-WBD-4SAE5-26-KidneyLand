package tn.SoftCare.Rendezvous_Service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateRendezVous;

    private String nomPatient;
    private String contact;
    private String type;
    private String statut;

    /** Optional link to Patient-Service (kidney_patient_db). */
    private Long patientId;

    /** Owner user id (from User-Service), set via {@code X-User-Id} through the gateway. */
    private Long userId;

    // --- Constructeur Vide (Obligatoire pour JPA) ---
    public Appointment() {
    }

    // --- Constructeur avec tout (Pratique) ---
    public Appointment(Long id, LocalDateTime dateRendezVous, String nomPatient, String contact, String type, String statut, Long patientId, Long userId) {
        this.id = id;
        this.dateRendezVous = dateRendezVous;
        this.nomPatient = nomPatient;
        this.contact = contact;
        this.type = type;
        this.statut = statut;
        this.patientId = patientId;
        this.userId = userId;
    }

    // --- GETTERS (Pour lire les valeurs) ---
    public Long getId() {
        return id;
    }

    public LocalDateTime getDateRendezVous() {
        return dateRendezVous;
    }

    public String getNomPatient() {
        return nomPatient;
    }

    public String getContact() {
        return contact;
    }

    public String getType() {
        return type;
    }

    public String getStatut() {
        return statut;
    }

    // --- SETTERS (Pour modifier les valeurs) ---
    public void setId(Long id) {
        this.id = id;
    }

    public void setDateRendezVous(LocalDateTime dateRendezVous) {
        this.dateRendezVous = dateRendezVous;
    }

    public void setNomPatient(String nomPatient) {
        this.nomPatient = nomPatient;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
}