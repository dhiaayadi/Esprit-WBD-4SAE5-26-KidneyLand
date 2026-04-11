import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment'; // 🌟 Import de l'environnement

@Injectable({
  providedIn: 'root'
})
export class HospitalizationService {

  // 🌟 On utilise l'URL de la Gateway (ex: 8080 ou 8222) au lieu du 8083
  private apiUrl = `${environment.apiUrl}/hospitalizations`;

  constructor(private http: HttpClient) {}

  // ==========================================
  // 🌟 NOUVELLES MÉTHODES : BED MANAGEMENT
  // ==========================================

  // Récupère la disposition des lits d'un département (Pointe vers le contrôleur des départements)
  getDepartmentLayout(departmentId: string): Observable<any> {
    return this.http.get<any>(`${environment.apiUrl}/departments/${departmentId}/layout`);
  }

  // Transfère un patient via Drag & Drop (Pointe vers le contrôleur des hospitalisations)
  transferPatientBed(hospitalizationId: string, targetDepartmentId: string, targetBedNumber: string): Observable<any> {
    const params = new HttpParams()
      .set('targetDepartmentId', targetDepartmentId)
      .set('targetBedNumber', targetBedNumber);

    // On passe un corps vide {} car les données sont dans les paramètres d'URL
    return this.http.put<any>(`${this.apiUrl}/${hospitalizationId}/transfer`, {}, { params });
  }

  // ==========================================
  // MÉTHODES EXISTANTES
  // ==========================================

  admitPatient(hospitalizationData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/admit`, hospitalizationData);
  }

  getPatientHistory(patientId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/patient/${patientId}`);
  }

  getAllHospitalizations(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  dischargePatient(id: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}/discharge`, {});
  }

  deleteHospitalization(id: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }

  getHospitalizationById(id: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${id}`);
  }

  updateHospitalization(id: string, data: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data);
  }

  addReport(hospitalizationId: string, reportData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/${hospitalizationId}/reports`, reportData);
  }

  updateReport(hospitalizationId: string, reportId: string, reportData: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${hospitalizationId}/reports/${reportId}`, reportData);
  }

  getStatistics(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/stats`);
  }

  getAvailableBeds(departmentId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/departments/${departmentId}/available-beds`);
  }

  getProlongedStays(daysThreshold: number): Observable<any[]> {
    // 🌟 Correction : On utilise this.apiUrl
    return this.http.get<any[]>(`${this.apiUrl}/prolonged-stays`);
  }

  getDeterioratingPatients(): Observable<any[]> {
    // 🌟 Attention ici : Cet appel va vers un autre microservice (clinical-monitoring) !
    // Il faut donc le faire passer par la Gateway (8080) avec le bon préfixe.
    return this.http.get<any[]>(`${environment.apiUrl}/clinical-monitoring/deteriorating?hours=24&minAlerts=3`);
  }

  searchHospitalizations(filters: any): Observable<any[]> {
    let params = new HttpParams();

    if (filters.patientId) params = params.append('patientId', filters.patientId);
    if (filters.departmentId) params = params.append('departmentId', filters.departmentId);
    if (filters.status) params = params.append('status', filters.status);
    if (filters.sortBy) params = params.append('sortBy', filters.sortBy);
    if (filters.sortDir) params = params.append('sortDir', filters.sortDir);

    // 🌟 Correction : On utilise this.apiUrl
    return this.http.get<any[]>(`${this.apiUrl}/search`, { params });
  }
  getTimeline(id: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${id}/timeline`);
  }
}
