package tn.SoftCare.Hospitalization.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HospitalizationDTO {

    private String id;
    private String patientId;
    private String departmentId;
    private String departmentName;
    private String bedNumber;

    private String reason;
    private String status;

    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;

    // ✅ ON UTILISE DTO AU LIEU DE ENTITY
    private List<ReportDTO> reports;
}