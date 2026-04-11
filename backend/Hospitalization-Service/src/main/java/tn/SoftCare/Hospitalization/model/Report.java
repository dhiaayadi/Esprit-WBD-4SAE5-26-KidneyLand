package tn.SoftCare.Hospitalization.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString(exclude = "hospitalization") // Empêche la boucle infinie
@Entity
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private LocalDateTime reportDate;

    private String diagnosis;

    private String notes;

    private String createdByUserId;

    // ❌ PAS ElementCollection dans ton cas (option simple)
    @ElementCollection
    private List<String> procedures;

    @ElementCollection
    private List<String> treatmentsPerformed;

    // 🔥 RELATION IMPORTANTE
    @ManyToOne
    @JoinColumn(name = "hospitalization_id")
    @JsonManagedReference
    @JsonIgnore
    private Hospitalization hospitalization;
}