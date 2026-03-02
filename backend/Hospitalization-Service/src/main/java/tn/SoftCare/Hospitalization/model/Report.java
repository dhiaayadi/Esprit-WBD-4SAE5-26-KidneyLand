package tn.SoftCare.Hospitalization.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "reports")
@EntityListeners(AuditingEntityListener.class)
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private LocalDateTime reportDate;
    private String diagnosis;
    private String notes;

    @ElementCollection
    @CollectionTable(name = "report_treatments", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "treatment")
    private List<String> treatmentsPerformed;

    @ElementCollection
    @CollectionTable(name = "report_procedures", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "procedure_name")
    private List<String> procedures;

    private String createdByUserId;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Lien de retour vers Hospitalization
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospitalization_id")
    @JsonIgnore // Évite les boucles infinies quand on transforme l'objet en JSON
    private Hospitalization hospitalization;
}