package tn.SoftCare.Patient_Service.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor  // <--- INDISPENSABLE pour MongoDB
@AllArgsConstructor // <--- Utile pour tes tests unitaires
public class HealthStats {
    private int averageBpm;
    private int heartRate;
    private double temperature;
    private int bloodPressure;
    private int sleepHours;
    private int sleepMinutes;
}