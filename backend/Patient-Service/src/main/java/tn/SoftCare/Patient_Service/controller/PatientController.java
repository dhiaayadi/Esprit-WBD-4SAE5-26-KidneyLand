package tn.SoftCare.Patient_Service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.SoftCare.Patient_Service.entity.DossierHistory;
import tn.SoftCare.Patient_Service.entity.DossierMedical;
import tn.SoftCare.Patient_Service.service.PatientService;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    @Autowired
    private PatientService service;

    // ==========================================
    // --- CRUD DE BASE ---
    // ==========================================

    @PostMapping("/creer")
    public DossierMedical creer(@RequestBody DossierMedical dossier) {
        return service.creerDossier(dossier);
    }

    @GetMapping("/all")
    public List<DossierMedical> getAll() {
        return service.getAllPatients();
    }

    @GetMapping("/{id}")
    public DossierMedical getById(@PathVariable String id) {
        return service.getPatientById(id);
    }

    @PutMapping("/modifier/{id}")
    public DossierMedical modifier(@PathVariable String id, @RequestBody DossierMedical dossier) {
        return service.modifierDossier(id, dossier);
    }

    @DeleteMapping("/supprimer/{id}")
    public void supprimer(@PathVariable String id) {
        service.supprimerDossier(id);
    }

    // ==========================================
    // --- ROUTES DE RECHERCHE ET MÉTIERS ---
    // ==========================================

    // ✅ CORRECTION : Une seule route pour la recherche globale
    @GetMapping("/search")
    public List<DossierMedical> rechercherPatients(@RequestParam("motCle") String motCle) {
        return service.rechercheGlobale(motCle);
    }

    @GetMapping("/cin/{cin}")
    public DossierMedical getByCin(@PathVariable String cin) {
        return service.trouverParCin(cin);
    }

    @GetMapping("/groupe")
    public List<DossierMedical> getByGroupe(@RequestParam("sang") String groupeSanguin) {
        return service.filtrerParGroupeSanguin(groupeSanguin);
    }

    @GetMapping("/urgences")
    public List<DossierMedical> getUrgences() {
        return service.obtenirPatientsUrgents();
    }

    // ==========================================
    // --- HISTORIQUE (TIMELINE) ---
    // ==========================================

    @GetMapping("/{id}/history")
    public List<DossierHistory> getHistory(@PathVariable String id) {
        return service.getHistorique(id);
    }
}