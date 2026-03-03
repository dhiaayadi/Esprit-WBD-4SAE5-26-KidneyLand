import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { PatientService } from '../../Shared/side-bar/patient.service';
import * as html2pdf from 'html2pdf.js'; // 👈 IMPORT IMPORTANT

@Component({
  selector: 'app-patient-stats',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './patient-stats.html',
  styleUrls: ['./patient-stats.css']
})
export class PatientStatsComponent implements OnInit {

  patients: any[] = [];
  isLoading = true;

  // 📊 Objets pour stocker nos statistiques
  kpi = { total: 0, urgences: 0, stables: 0, nouveaux: 0, ageMoyen: 0 };
  
  classificationIMC = { maigreur: 0, normal: 0, surpoids: 0, obesite: 0 };
  
  demographieAge = { mineurs: 0, jeunes: 0, adultes: 0, seniors: 0 };

  patientsUrgentsList: any[] = []; 

  constructor(
    private readonly patientService: PatientService,
    private readonly cdr: ChangeDetectorRef // ⚡ LE CORRECTIF EST ICI
  ) {}

  ngOnInit(): void {
    this.chargerEtAnalyserDonnees();
  }

  // 🚀 Récupération des données avec rafraîchissement forcé
  chargerEtAnalyserDonnees() {
    this.isLoading = true; // S'assure que le chargement est actif au début

    this.patientService.getAllPatients().subscribe({
      next: (data) => {
        this.patients = data;
        this.calculerStatistiques();
        
        this.isLoading = false; // Fin du chargement
        this.cdr.detectChanges(); // ⚡ FORCE L'AFFICHAGE IMMÉDIAT (Évite le double-clic !)
      },
      error: (err) => {
        console.error('Erreur lors de la récupération des données', err);
        this.isLoading = false;
        this.cdr.detectChanges(); // ⚡ Force l'affichage même en cas d'erreur
      }
    });
  }

  // 🧠 Algorithmes de Classification
  private calculerStatistiques() {
    // Réinitialisation des compteurs pour éviter les cumuls si on recharge la page
    this.kpi = { total: 0, urgences: 0, stables: 0, nouveaux: 0, ageMoyen: 0 };
    this.classificationIMC = { maigreur: 0, normal: 0, surpoids: 0, obesite: 0 };
    this.demographieAge = { mineurs: 0, jeunes: 0, adultes: 0, seniors: 0 };
    this.patientsUrgentsList = [];
    
    this.kpi.total = this.patients.length;
    let sommeAges = 0;
    let nbPatientsAvecAge = 0;
    const anneeActuelle = new Date().getFullYear();

    this.patients.forEach(p => {
      // --- A. Classification par Triage ---
      if (p.statutActuel === 'Urgence Critique') {
        this.kpi.urgences++;
        this.patientsUrgentsList.push(p);
      } else if (p.statutActuel === 'Stable') {
        this.kpi.stables++;
      } else {
        this.kpi.nouveaux++;
      }

      // --- B. Classification Démographique (Âge) ---
      if (p.anneeNaissance) {
        const age = anneeActuelle - p.anneeNaissance;
        sommeAges += age;
        nbPatientsAvecAge++;

        if (age < 18) this.demographieAge.mineurs++;
        else if (age <= 35) this.demographieAge.jeunes++;
        else if (age <= 60) this.demographieAge.adultes++;
        else this.demographieAge.seniors++;
      }

      // --- C. Classification par IMC (BMI) ---
      if (p.poids && p.taille) {
        const tailleMetre = p.taille / 100;
        const imc = p.poids / (tailleMetre * tailleMetre);

        if (imc < 18.5) this.classificationIMC.maigreur++;
        else if (imc < 25) this.classificationIMC.normal++;
        else if (imc < 30) this.classificationIMC.surpoids++;
        else this.classificationIMC.obesite++;
      }
    });

    if (nbPatientsAvecAge > 0) {
      this.kpi.ageMoyen = Math.round(sommeAges / nbPatientsAvecAge);
    }
  }

  getPourcentage(valeur: number): number {
    return this.kpi.total === 0 ? 0 : Math.round((valeur / this.kpi.total) * 100);
  }
}