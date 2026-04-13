import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User } from '../models/user.model';

export interface UserUpdatePayload {
  username?: string;
  email?: string;
  password?: string;
  role?: string;
}

@Injectable({ providedIn: 'root' })
export class UsersApiService {
  /** Aligned with Gateway route {@code Path=/users/**} */
  private readonly base = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  list(): Observable<User[]> {
    return this.http.get<User[]>(this.base);
  }

  getById(id: number): Observable<User> {
    return this.http.get<User>(`${this.base}/${id}`);
  }

  update(id: number, body: UserUpdatePayload): Observable<User> {
    return this.http.put<User>(`${this.base}/${id}`, body);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
