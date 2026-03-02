package tn.SoftCare.Patient_Service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.SoftCare.Patient_Service.entity.DossierHistory;
import tn.SoftCare.Patient_Service.entity.DossierMedical;
import tn.SoftCare.Patient_Service.entity.MedicalEvent;
import tn.SoftCare.Patient_Service.repository.DossierRepository;
import tn.SoftCare.Patient_Service.repository.HistoryRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PatientService {

    @Autowired private DossierRepository dossierRepo;
    @Autowired private HistoryRepository historyRepo;

    // ==========================================
    // 🧠 LOGIQUE MÉTIER : TRIAGE AUTOMATIQUE
    // ==========================================
    private void evaluerStatutPatient(DossierMedical dossier) {
        if (dossier.getHealthStats() != null) {
            Double temp = dossier.getHealthStats().getTemperature();
            Integer hr = dossier.getHealthStats().getHeartRate();

            if ((temp != null && (temp >= 38.5 || temp <= 35.0)) ||
                    (hr != null && (hr > 110 || hr < 50))) {
                dossier.setStatutActuel("Urgence Critique");
            } else {
                dossier.setStatutActuel("Stable");
            }
        } else {
            dossier.setStatutActuel("Nouveau");
        }
    }

    // ==========================================
    // ⏳ LOGIQUE MÉTIER : TRAÇABILITÉ (Adapté à ton Entité !)
    // ==========================================
    private void enregistrerHistorique(String dossierId, String actionType, String auteur, Object ancienEtat) {
        DossierHistory history = new DossierHistory();
        history.setDossierId(dossierId);
        history.setActionType(actionType); // Utilise ton attribut
        history.setAuteurAction(auteur);   // Utilise ton attribut
        history.setDateAction(LocalDateTime.now()); // Utilise ton attribut
        history.setAncienEtat(ancienEtat); // Stocke l'ancien état (Super idée !)
        historyRepo.save(history);
    }

    // ==========================================
    // 🚀 CRUD AVEC AUDIT INTÉGRÉ
    // ==========================================
    public DossierMedical creerDossier(DossierMedical dossier) {
        evaluerStatutPatient(dossier);
        DossierMedical savedDossier = dossierRepo.save(dossier);

        // Trace : Aucun ancien état car c'est une création
        enregistrerHistorique(savedDossier.getId(), "CRÉATION", "Système / Admin", null);
        return savedDossier;
    }

    public DossierMedical modifierDossier(String id, DossierMedical nouveauDossier) {
        // 1. On récupère l'ancien dossier AVANT de le modifier pour l'historique
        DossierMedical ancienDossier = dossierRepo.findById(id).orElse(null);

        // 2. On applique les modifications
        nouveauDossier.setId(id);
        evaluerStatutPatient(nouveauDossier);
        DossierMedical updatedDossier = dossierRepo.save(nouveauDossier);

        // 3. Trace : On sauvegarde l'action et l'ancien état
        enregistrerHistorique(id, "MODIFICATION", "Système / Admin", ancienDossier);
        return updatedDossier;
    }

    public List<DossierMedical> getAllPatients() {
        return dossierRepo.findAll();
    }

    public DossierMedical getPatientById(String id) {
        return dossierRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé avec l'ID : " + id));
    }

    public void supprimerDossier(String id) {
        dossierRepo.deleteById(id);
    }

    // --- RECHERCHES ---
    public DossierMedical trouverParCin(String cin) {
        return dossierRepo.findByCin(cin).orElseThrow(() -> new RuntimeException("CIN non trouvé"));
    }

    public List<DossierMedical> trouverParNom(String nom) {
        return dossierRepo.findByNomIgnoreCase(nom);
    }

    public List<DossierMedical> filtrerParGroupeSanguin(String groupe) {
        return dossierRepo.findByGroupeSanguin(groupe);
    }

    public List<DossierMedical> rechercheGlobale(String motCle) {
        return dossierRepo.rechercherParNomOuPrenom(motCle);
    }

    public List<DossierMedical> obtenirPatientsUrgents() {
        return dossierRepo.trouverPatientsUrgent();
    }

    public List<DossierHistory> getHistorique(String id) {
        return historyRepo.findByDossierId(id);
    }
}