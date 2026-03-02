package tn.SoftCare.Rendezvous_Service.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class AppointmentType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private Integer estimatedDuration; // en minutes
    private Boolean requiresPreparation;
    private String colorCode; // Hex pour le frontend

    @OneToMany(mappedBy = "appointmentType")
    @JsonIgnore
    private List<Appointment> appointments;

    @OneToMany(mappedBy = "appointmentType", cascade = CascadeType.ALL)
    @JsonIgnore
    @JsonManagedReference
    private List<CareRequirement> careRequirements;
}