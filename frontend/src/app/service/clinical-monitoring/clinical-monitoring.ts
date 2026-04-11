import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';  // 🌟 Import de l'environnement

// Interfaces pour typer nos données
export interface VitalSign {
  id?: string;
  hospitalizationId: string;
  patientId?: string;
  temperature: number;
  systolicPressure: number;
  diastolicPressure: number;
  heartRate: number;
  oxygenLevel?: number;
  recordedAt?: string;
}

export interface ClinicalObservation {
  id?: string;
  hospitalizationId: string;
  userId: string;
  observationText: string;
  observationType: string;
  observationDate?: string;
}

export interface ClinicalAlert {
  id: string;
  hospitalizationId: string;
  vitalSignId: string;
  alertType: string;
  alertLevel: string;
  message: string;
  triggeredAt: string;
  isAcknowledged: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ClinicalMonitoringService {

  // 🌟 On utilise l'URL de la Gateway (8080) au lieu du 8082
  private apiUrl = `${environment.apiUrl}/clinical-monitoring`;

  constructor(private http: HttpClient) { }

  // -------------------------
  // VITAL SIGNS (Signes vitaux)
  // -------------------------
  recordVitals(vitals: VitalSign): Observable<VitalSign> {
    return this.http.post<VitalSign>(`${this.apiUrl}/vitals`, vitals);
  }

  getVitalsByHospitalization(hospitalizationId: string): Observable<VitalSign[]> {
    return this.http.get<VitalSign[]>(`${this.apiUrl}/vitals/hospitalization/${hospitalizationId}`);
  }

  // -------------------------
  // OBSERVATIONS (Notes cliniques)
  // -------------------------
  addObservation(observation: ClinicalObservation): Observable<ClinicalObservation> {
    return this.http.post<ClinicalObservation>(`${this.apiUrl}/observations`, observation);
  }

  getObservationsByHospitalization(hospitalizationId: string): Observable<ClinicalObservation[]> {
    return this.http.get<ClinicalObservation[]>(`${this.apiUrl}/observations/hospitalization/${hospitalizationId}`);
  }

  // -------------------------
  // ALERTS (Alertes critiques)
  // -------------------------
  getActiveAlerts(): Observable<ClinicalAlert[]> {
    return this.http.get<ClinicalAlert[]>(`${this.apiUrl}/alerts`);
  }

  acknowledgeAlert(alertId: string): Observable<ClinicalAlert> {
    return this.http.put<ClinicalAlert>(`${this.apiUrl}/alerts/${alertId}/acknowledge`, {});
  }

  // 2. Acquittement de masse
  acknowledgeAllAlerts(id: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/acknowledge-all`, {}).pipe(
      tap(res => console.log("Réponse du serveur après clear all:", res))
    );
  }
}
