import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  // ⚠️ Remplacez le port par celui de votre notification-service
  private apiUrl = 'http://localhost:8085/api/notifications/recent';

  constructor(private http: HttpClient) {}

  getRecentNotifications(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }
}
