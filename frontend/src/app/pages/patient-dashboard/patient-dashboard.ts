import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router'; // 👈 RouterModule ajouté
import { PatientService } from '../../Shared/side-bar/patient.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-patient-dashboard',
  standalone: true,
  // 🚨 Indispensable d'ajouter RouterModule ici pour que le lien "Retour" marche
  imports: [CommonModule, ReactiveFormsModule, RouterModule], 
  templateUrl: './patient-dashboard.html',
  styleUrls: ['./patient-dashboard.css']
})
export class PatientDashboardComponent implements OnInit, OnDestroy {
  currentPatient: any = null;
  historiqueMedical: any[] = [];
  private routeSub!: Subscription;

  constructor(
    private readonly patientService: PatientService,
    private readonly route: ActivatedRoute,
    private readonly cdr: ChangeDetectorRef // ⚡ Force la mise à jour de l'écran
  ) {}

  ngOnInit(): void {
    // 🔄 Écoute dynamique de l'URL pour récupérer l'ID
    this.routeSub = this.route.params.subscribe(params => {
      const id = params['id'];
      if (id) {
        this.chargerDonnees(id);
      }
    });
  }

  chargerDonnees(id: string) {
    // 1. Charger les données du patient
    this.patientService.getPatientById(id).subscribe({
      next: (data) => {
        this.currentPatient = data;
        console.log("✅ Patient chargé depuis MongoDB :", this.currentPatient);
        this.cdr.detectChanges(); // ⚡ Enlève le chargement infini !
      },
      error: (err) => {
        console.error("❌ Erreur de chargement du patient :", err);
        // On met une fausse donnée pour arrêter le spinner en cas d'erreur serveur
        this.currentPatient = { erreur: true }; 
        this.cdr.detectChanges();
      }
    });

    // 2. Charger la Timeline d'Audit
    this.patientService.getHistorique(id).subscribe({
      next: (history) => {
        // Tri décroissant (Le plus récent en haut de la timeline)
        this.historiqueMedical = history.sort((a, b) => 
          new Date(b.dateAction).getTime() - new Date(a.dateAction).getTime()
        );
        this.cdr.detectChanges(); // ⚡ Force l'affichage de la Timeline
      },
      error: (err) => console.error("❌ Erreur de chargement de l'historique :", err)
    });
  }

  // 🧮 CALCUL AUTOMATIQUE DE L'IMC
  get calculerBMI(): string {
    if (this.currentPatient?.poids && this.currentPatient?.taille) {
      const imc = this.currentPatient.poids / Math.pow(this.currentPatient.taille / 100, 2);
      return imc.toFixed(1);
    }
    return '--';
  }

  ngOnDestroy(): void {
    // Nettoyage de la mémoire quand on quitte la page
    if (this.routeSub) {
      this.routeSub.unsubscribe();
    }
  }
}