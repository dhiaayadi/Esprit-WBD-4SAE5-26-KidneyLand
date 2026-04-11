package tn.SoftCare.Clinical.Monitoring.dto;

import lombok.Data;

@Data
public class HospitalizationDTO {
    private String id;
    private String patientId;
    private String departmentId;
    private String departmentName; // 🌟 Nouveau champ
    private String bedNumber;
}