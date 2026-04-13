import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { HospitalizationRecord } from '../models/hospitalization.model';

@Injectable({ providedIn: 'root' })
export class HospitalizationApiService {
  private readonly base = `${environment.apiUrl}/hospitalizations`;

  constructor(private http: HttpClient) {}

  list(): Observable<HospitalizationRecord[]> {
    return this.http.get<HospitalizationRecord[]>(this.base);
  }

  admit(record: HospitalizationRecord): Observable<HospitalizationRecord> {
    return this.http.post<HospitalizationRecord>(`${this.base}/admit`, record);
  }

  discharge(id: string): Observable<HospitalizationRecord> {
    return this.http.put<HospitalizationRecord>(`${this.base}/${id}/discharge`, {});
  }

  byPatient(patientId: string): Observable<HospitalizationRecord[]> {
    return this.http.get<HospitalizationRecord[]>(`${this.base}/patient/${encodeURIComponent(patientId)}`);
  }
}
