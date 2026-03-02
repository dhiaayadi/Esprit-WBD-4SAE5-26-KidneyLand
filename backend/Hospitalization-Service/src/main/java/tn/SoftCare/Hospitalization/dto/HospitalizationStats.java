package tn.SoftCare.Hospitalization.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalizationStats {

    private long totalAdmissions;
    private long activePatients;
    private long dischargedPatients;
    private double averageStayDays;
    private List<CauseStat> frequentCauses;

    // 🌟 NOUVEAU : Liste pour les statistiques par département
    private List<DepartmentStat> patientsByDepartment;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CauseStat {
        private String reason;
        private long count;
    }

    // 🌟 NOUVEAU : Sous-classe pour relier un département à son nombre de patients
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentStat {
        private String departmentName;
        private long count;
    }
}