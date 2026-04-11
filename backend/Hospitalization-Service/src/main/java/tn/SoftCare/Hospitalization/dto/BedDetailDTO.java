package tn.SoftCare.Hospitalization.dto;

import lombok.Data;

@Data
public class BedDetailDTO {
    private String bedNumber;
    private boolean isOccupied;

    // Informations du patient actuel (null si le lit est vide)
    private String currentHospitalizationId;
    private String currentPatientId;
}