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
@Table(name = "hospitalization_records")
@EntityListeners(AuditingEntityListener.class)
public class HospitalizationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String patientId;

    // --- DONNÉES DU DÉPARTEMENT (Aplaties) ---
    // Au lieu d'une entité séparée, on stocke juste les infos ici
    private String departmentName;
    private String departmentType;
    private String bedNumber;

    // --- DONNÉES DE L'HOSPITALISATION ---
    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;

    @Column(length = 500)
    private String reason;

    @Column(nullable = false)
    private String status;

    @Transient
    private Long totalStayDays;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // --- DONNÉES DES RAPPORTS (Collection imbriquée) ---
    // Les rapports ne sont plus des entités, mais des objets stockés dans une table secondaire liée
    @ElementCollection
    @CollectionTable(name = "hospitalization_reports", joinColumns = @JoinColumn(name = "hospitalization_id"))
    private List<ReportDetail> reports = new ArrayList<>();

    // @Embeddable signifie "Je ne suis pas une table principale, j'existe à l'intérieur de l'entité"
    @Embeddable
    @Data
    public static class ReportDetail {
        private LocalDateTime reportDate;
        private String diagnosis;
        private String notes;
        private String createdByUserId;

        // ⚠️ ATTENTION JPA : On ne peut pas mettre de @ElementCollection (List) à l'intérieur d'un @Embeddable facilement.
        // Solution : Stocker les listes sous forme de texte séparé par des virgules, ou de JSON.
        private String procedures; // ex: "Scanner, Prise de sang"
        private String treatmentsPerformed;
    }
}