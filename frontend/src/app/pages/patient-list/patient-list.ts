import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { PatientService } from '../../Shared/side-bar/patient.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-patient-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './patient-list.html',
  styleUrls: ['./patient-list.css']
})
export class PatientListComponent implements OnInit {
  
  listePatients: any[] = [];
  patientForm!: FormGroup;
  isEditMode = false; 
  patientToEditId: string | null = null;

  constructor(
    private readonly fb: FormBuilder, 
    private readonly patientService: PatientService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef // ⚡ Permet de forcer le rafraîchissement immédiat de la vue
  ) {}

  ngOnInit(): void {
    this.initialiserFormulaire();
    this.chargerPatients(); 
  }

  initialiserFormulaire() {
    this.patientForm = this.fb.group({
      prenom: ['', [Validators.required, Validators.minLength(2)]],
      nom: ['', Validators.required],
      cin: ['', [Validators.required, Validators.pattern('^[0-9]{8}$')]],
      email: ['', [Validators.required, Validators.email]],
      sexe: ['Homme'],
      anneeNaissance: ['', [Validators.required, Validators.min(1900)]],
      poids: [null],
      taille: [null],
      groupeSanguin: ['O+'],
      healthStats: this.fb.group({
        heartRate: [null],
        temperature: [null],
        bloodPressure: [null],
        sleepHours: [null]
      })
    });
  }

  chargerPatients() {
    this.patientService.getAllPatients().subscribe({
      next: (data: any) => {
        if (Array.isArray(data)) {
          this.listePatients = data;
        } else if (data && data.content) {
          this.listePatients = data.content; 
        } else if (data && data._embedded) {
          this.listePatients = data._embedded.dossierMedicals || data._embedded.patients || []; 
        } else {
          this.listePatients = [];
        }
        
        // ⚡ Force l'interface HTML à afficher la nouvelle liste immédiatement !
        this.cdr.detectChanges(); 
      },
      error: (err) => console.error("Erreur API :", err)
    });
  }

  preparerAjout() {
    this.isEditMode = false;
    this.patientToEditId = null;
    this.patientForm.reset({ sexe: 'Homme', groupeSanguin: 'O+' });
    const tab = document.getElementById('pills-personal-tab');
    if (tab) tab.click();
  }

  preparerModification(patient: any) {
    this.isEditMode = true;
    this.patientToEditId = patient.id || patient._id;
    this.patientForm.patchValue(patient); 
    const tab = document.getElementById('pills-personal-tab');
    if (tab) tab.click();
  }

  // ==========================================
  // 🚀 ACTION DIRECTE : 1 SEUL CLIC POUR SAUVEGARDER
  // ==========================================
  onSubmit() {
    if (this.patientForm.valid) {
      if (this.isEditMode && this.patientToEditId) {
        
        // --- 1. ENREGISTREMENT DIRECT POUR LA MODIFICATION ---
        this.patientService.modifierPatient(this.patientToEditId, this.patientForm.value).subscribe({
          next: () => {
            this.chargerPatients(); // Rafraîchit le tableau automatiquement
            this.fermerModal(); // Ferme le formulaire
            
            // Affiche le message de succès (comme demandé)
            Swal.fire("Enregistré !", "Les modifications ont été sauvegardées avec succès.", "success");
          },
          error: () => Swal.fire("Erreur", "La modification a échoué.", "error")
        });

      } else {
        
        // --- 2. ENREGISTREMENT DIRECT POUR L'AJOUT ---
        this.patientService.creerDossier(this.patientForm.value).subscribe({
          next: () => {
            this.chargerPatients(); // Rafraîchit le tableau automatiquement
            this.fermerModal(); // Ferme le formulaire
            
            // Affiche le message "Draggable" (comme demandé)
            Swal.fire({
              title: "Patient ajouté avec succès !", 
              icon: "success",
              draggable: true
            });
          },
          error: () => Swal.fire("Erreur", "L'ajout a échoué.", "error")
        });
      }
    } else {
      // Message si des champs sont vides
      Swal.fire({
        icon: "error",
        title: "Formulaire incomplet",
        text: "Veuillez remplir tous les champs obligatoires !"
      });
      this.patientForm.markAllAsTouched();
    }
  }

  // ==========================================
  // 🚀 SUPPRESSION (Garde la demande de confirmation "Are you sure?")
  // ==========================================
  supprimerPatient(id: string, nom: string, prenom: string) {
    
    Swal.fire({
      title: "Êtes-vous sûr ?",
      text: `Vous allez supprimer le dossier de ${prenom} ${nom}. C'est irréversible !`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Oui, supprimer !"
    }).then((result) => {
      // L'action s'exécute uniquement si on clique sur "Oui"
      if (result.isConfirmed) {
        this.patientService.supprimerPatient(id).subscribe({
          next: () => {
            this.chargerPatients(); // Met à jour le tableau en direct
            
            Swal.fire({
              title: "Supprimé !",
              text: "Le patient a été supprimé de la base de données.",
              icon: "success"
            });
          },
          error: () => Swal.fire("Erreur", "Une erreur s'est produite.", "error")
        });
      }
    });
  }

  voirDashboard(id: string) {
    if (id) {
      this.router.navigate(['/patient-dashboard', id]);
    }
  }

  private fermerModal() {
    const closeBtn = document.getElementById('closeModalBtn');
    if (closeBtn) closeBtn.click();
  }
}