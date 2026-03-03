import { Routes } from '@angular/router';
import { PatientDashboardComponent } from './pages/patient-dashboard/patient-dashboard';
import { PatientListComponent } from './pages/patient-list/patient-list'; 
import { PatientStatsComponent } from './pages/patient-stats/patient-stats';

export const routes: Routes = [
  // 1. La route par défaut : redirige vers la LISTE au démarrage
  { 
    path: '', 
    redirectTo: 'patient-list', 
    pathMatch: 'full' 
  },

  // 2. Le Dashboard AVEC l'ID du patient
  { 
    path: 'patient-dashboard/:id', 
    component: PatientDashboardComponent, 
    title: 'KidneyLand - Dossier Patient Détaillé' 
  },

  // 3. Le Dashboard SANS ID
  { 
    path: 'patient-dashboard', 
    component: PatientDashboardComponent, 
    title: 'KidneyLand - Tableau de bord Général' 
  },

  // 4. La Liste des Patients
  { 
    path: 'patient-list', 
    component: PatientListComponent, 
    title: 'KidneyLand - Liste des Patients' 
  },

  // 5. 📊 La nouvelle route pour les Statistiques
  { 
    path: 'patient-stats', 
    component: PatientStatsComponent, 
    title: 'KidneyLand - Statistiques Avancées' 
  }
];