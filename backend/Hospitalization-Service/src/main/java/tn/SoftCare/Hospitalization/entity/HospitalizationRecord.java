package tn.SoftCare.Hospitalization.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hospitalizations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalizationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId; // L'ID qui fait le lien avec Patient-Service
    private String bedNumber;
    private String reason;
}