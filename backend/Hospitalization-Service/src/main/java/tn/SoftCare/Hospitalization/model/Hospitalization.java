package tn.SoftCare.Hospitalization.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "hospitalizations")
@EntityListeners(AuditingEntityListener.class)
public class Hospitalization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String patientId;
    private String departmentId;
    private String bedNumber;

    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;
    private String reason;
    private String status;

    @Transient // Indique à la base de données de NE PAS créer de colonne pour ça
    private Long totalStayDays;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Relation One-To-Many avec les rapports
    @OneToMany(mappedBy = "hospitalization", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Report> reports = new ArrayList<>();
}