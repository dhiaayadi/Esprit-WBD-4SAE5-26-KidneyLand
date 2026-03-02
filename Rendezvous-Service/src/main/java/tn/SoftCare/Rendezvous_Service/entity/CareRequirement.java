package tn.SoftCare.Rendezvous_Service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class CareRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer requiredQuantity;

    @ManyToOne
    @JoinColumn(name = "appointment_type_id")
    @JsonBackReference
    private AppointmentType appointmentType;

    // CHANGEMENT ICI : On stocke l'ID, pas l'objet entier
    private Long inventoryItemId;
}