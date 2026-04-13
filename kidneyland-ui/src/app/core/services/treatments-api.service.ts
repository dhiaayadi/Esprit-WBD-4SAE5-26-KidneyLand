import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Treatment } from '../models/treatment.model';

@Injectable({ providedIn: 'root' })
export class TreatmentsApiService {
  private readonly base = `${environment.apiUrl}/api/treatments`;

  constructor(private http: HttpClient) {}

  list(): Observable<Treatment[]> {
    return this.http.get<Treatment[]>(this.base);
  }

  create(t: Treatment): Observable<Treatment> {
    return this.http.post<Treatment>(this.base, t);
  }

  byPatient(patientId: string): Observable<Treatment[]> {
    return this.http.get<Treatment[]>(`${this.base}/patient/${encodeURIComponent(patientId)}`);
  }
}
