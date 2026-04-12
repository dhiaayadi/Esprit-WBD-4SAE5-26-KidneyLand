import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Appointment } from '../models/appointment.model';

@Injectable({ providedIn: 'root' })
export class AppointmentsApiService {
  private readonly base = `${environment.apiUrl}/rendezvous-service/api/appointments`;

  constructor(private http: HttpClient) {}

  list(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(this.base);
  }

  getById(id: number): Observable<Appointment> {
    return this.http.get<Appointment>(`${this.base}/${id}`);
  }

  create(a: Appointment): Observable<Appointment> {
    return this.http.post<Appointment>(this.base, a);
  }

  update(id: number, a: Appointment): Observable<Appointment> {
    return this.http.put<Appointment>(`${this.base}/${id}`, a);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  byPatient(nom: string): Observable<Appointment[]> {
    return this.http
      .get<Appointment[] | null>(`${this.base}/search/patient/${encodeURIComponent(nom)}`)
      .pipe(map((data) => data ?? []));
  }

  byStatut(statut: string): Observable<Appointment[]> {
    return this.http
      .get<Appointment[] | null>(`${this.base}/search/statut/${encodeURIComponent(statut)}`)
      .pipe(map((data) => data ?? []));
  }
}
