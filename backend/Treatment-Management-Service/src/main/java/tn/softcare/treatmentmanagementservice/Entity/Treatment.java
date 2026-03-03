package tn.softcare.treatmentmanagementservice.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "treatments")
@Data
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // For auto-incrementing ID
    private Long id;

    @Column(nullable = false)
    private String patientId;

    @Column(nullable = false)
    private String doctorId;

    private String medicationName;
    private String dosage;
    private String frequency;

    private Integer dosesPerDay;
    private LocalDate nextRefillDate;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(unique = true)
    private String accessUrlToken;

    private String status; // ACTIVE, COMPLETED, CANCELLED, PAUSED
}