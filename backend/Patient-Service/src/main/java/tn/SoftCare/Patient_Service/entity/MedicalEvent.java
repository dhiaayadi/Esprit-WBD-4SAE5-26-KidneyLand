package tn.SoftCare.Patient_Service.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MedicalEvent {
    // --- Anciens champs requis par ton PatientService ---
    private String type;
    private String auteur;
    private LocalDateTime dateSaisie;
    private LocalDateTime dateEvenement;

    // --- Nouveaux champs requis pour l'affichage Angular ---
    private String doctor;
    private String diagnosis;
    private String date;
    private String img;
}