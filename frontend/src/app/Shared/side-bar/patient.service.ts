import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PatientService {
  private readonly apiUrl = 'http://localhost:8082/api/patients'; 

  constructor(private readonly http: HttpClient) { }

  getPatientById(id: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  creerDossier(patientData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/creer`, patientData);
  }

  getAllPatients(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/all`);
  }

  modifierPatient(id: string, patientData: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/modifier/${id}`, patientData);
  }

  supprimerPatient(id: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/supprimer/${id}`);
  }

  getHistorique(id: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${id}/history`);
  }

  // 🔍 NOUVELLE MÉTHODE : Recherche via ton @Query Backend
  rechercherPatients(motCle: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/search?motCle=${motCle}`);
  }
}