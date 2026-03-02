package tn.SoftCare.Patient_Service.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "dossiers")
public class DossierMedical {
    @Id
    private String id;

    // 1. Identité du patient
    private String nom;
    private String prenom;
    private String email;
    private String cin;

    // 2. Infos Médicales de base
    private String groupeSanguin;
    private String sexe;
    private int anneeNaissance;
    private String statutActuel; // ex: "Stable", "Critique"

    // 3. Mesures pour le Body Mass Index (BMI)
    private double poids; // en kg
    private double taille; // en cm
    private String statutBmi; // ex: "Normal (45.5)"

    // 4. Les 4 cartes statistiques (Rythme, Température...)
    private HealthStats healthStats;

    // 5. Le tableau d'historique (Renommé en 'timeline' pour réparer l'erreur dans PatientService)
    private List<MedicalEvent> timeline = new ArrayList<>();

    // 6. La liste de droite "Upcoming Appointments" (Rendez-vous)
    private List<Appointment> upcomingAppointments = new ArrayList<>();
}