package tn.SoftCare.Hospitalization.dto;

import lombok.Data;
import java.util.List;

@Data
public class DepartmentLayoutDTO {
    private String departmentId;
    private String departmentName;
    private int totalCapacity;
    private int currentOccupancy;
    private List<BedDetailDTO> beds;
}