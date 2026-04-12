package tn.SoftCare.Hospitalization.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "departments")
@EntityListeners(AuditingEntityListener.class)
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Génère un ID unique type String (comme Mongo)
    private String id;

    private String name;        // e.g., "Cardiology"
    private String type;        // "ICU", "Pediatrics", "General"
    private String location;    // "Building A, Floor 2"

    private int totalCapacity;
    private int currentOccupancy;

    // En SQL, on utilise @ElementCollection pour stocker une liste de sous-objets simples
    @ElementCollection
    @CollectionTable(name = "department_beds", joinColumns = @JoinColumn(name = "department_id"))
    private List<Bed> beds = new ArrayList<>();

    private String status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // On utilise @Embeddable pour dire à JPA que cet objet sera stocké dans une table liée
    @Embeddable
    @Data
    public static class Bed {
        private String bedNumber;
        private boolean isOccupied;
    }
}