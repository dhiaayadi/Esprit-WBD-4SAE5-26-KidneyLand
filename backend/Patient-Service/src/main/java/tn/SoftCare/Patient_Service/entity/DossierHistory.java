package tn.SoftCare.Patient_Service.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "dossier_history")
public class DossierHistory {
    @Id
    private String id;
    private String dossierId;      // Lien vers le dossier original
    private String actionType;     // "MODIFICATION", "AJOUT_EVENT"
    private String auteurAction;
    private LocalDateTime dateAction;
    private Object ancienEtat;     // On stocke une copie de l'ancien dossier (JSON)
}