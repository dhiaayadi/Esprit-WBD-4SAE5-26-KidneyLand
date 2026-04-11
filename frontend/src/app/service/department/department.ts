import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment'; // 🌟 Import de l'environnement

@Injectable({
  providedIn: 'root'
})
export class DepartmentService {

  // 🌟 On utilise l'URL de la Gateway (8080) au lieu du 8083
  private apiUrl = `${environment.apiUrl}/departments`;

  constructor(private http: HttpClient) { }

  createDepartment(department: any): Observable<any> {
    return this.http.post(this.apiUrl, department);
  }

  getAllDepartments(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  getDepartmentById(id: string) {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  updateDepartment(id: string, department: any) {
    return this.http.put<any>(`${this.apiUrl}/${id}`, department);
  }

  deleteDepartment(id: string) {
    return this.http.delete<any>(`${this.apiUrl}/${id}`);
  }

  searchDepartments(filters: any): Observable<any[]> {
    let params = new HttpParams();

    if (filters.name) params = params.append('name', filters.name);
    if (filters.type) params = params.append('type', filters.type);
    if (filters.status) params = params.append('status', filters.status);
    if (filters.sortBy) params = params.append('sortBy', filters.sortBy);
    if (filters.sortDir) params = params.append('sortDir', filters.sortDir);

    // 🌟 Correction : On utilise this.apiUrl au lieu d'écrire l'URL en dur
    return this.http.get<any[]>(`${this.apiUrl}/search`, { params });
  }
}
