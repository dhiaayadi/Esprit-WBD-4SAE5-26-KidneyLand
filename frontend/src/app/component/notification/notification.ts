import { Component, OnInit,ChangeDetectorRef} from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../service/notification';
import { ClinicalMonitoringService } from '../../service/clinical-monitoring/clinical-monitoring';
import Swal from 'sweetalert2';

@Component({

  selector: 'app-notifications-bell',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="dropdown">
      <button class="btn btn-light dropdown-toggle position-relative" type="button" data-bs-toggle="dropdown" aria-expanded="false">
        <i class="fa fa-bell text-warning fs-5"></i>
        <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger"
              *ngIf="notifications.length > 0">
          {{ notifications.length }}
        </span>
      </button>

      <ul class="dropdown-menu dropdown-menu-end p-0 shadow border-0" style="width: 350px; max-height: 500px; overflow: hidden;">
        <div class="bg-primary text-white p-2 d-flex justify-content-between align-items-center">
          <span class="fw-bold ms-2">Alerts ({{ notifications.length }})</span>
          <button *ngIf="notifications.length > 0"
                  class="btn btn-xs btn-light py-0 px-2 fw-bold"
                  style="font-size: 11px; color: #0d6efd;"
                  (click)="acknowledgeAll($event)">
            <i class="fa fa-check-double me-1"></i> Clear All
          </button>
        </div>

        <div style="max-height: 400px; overflow-y: auto;">
          <li *ngIf="notifications.length === 0" class="text-center text-muted p-4">
            <i class="fa fa-bell-slash mb-2 d-block fs-3 opacity-50"></i>
            No active alerts
          </li>

          <li *ngFor="let notif of notifications"
              class="notification-item border-bottom p-3 d-flex justify-content-between align-items-start">
            <div>
              <div class="d-flex align-items-center mb-1">
                <span class="badge" [ngClass]="notif.alertLevel === 'CRITICAL' ? 'bg-danger' : 'bg-warning'">
                  {{ notif.alertLevel }}
                </span>
                <small class="text-muted ms-2">{{ notif.triggeredAt | date:'shortTime' }}</small>
              </div>
              <p class="mb-1 text-dark fw-medium" style="font-size: 12px; line-height: 1.2;">{{ notif.message }}</p>
              <small class="text-secondary">Patient: {{ notif.hospitalizationId }}</small>
            </div>

            <button class="btn btn-sm btn-outline-success ms-2 rounded-circle"
                    (click)="acknowledgeAlert($event, notif)">
              <i class="fa fa-check"></i>
            </button>
          </li>
        </div>
      </ul>
    </div>
  `,
  styles: [`
    .notification-item:hover { background-color: #f8f9fa; }
    .btn-xs { padding: 2px 8px; border-radius: 4px; border: none; }
  `]
})
export class NotificationsBellComponent implements OnInit {
  notifications: any[] = [];

  constructor(
    private notifService: NotificationService,
    private clinicalService: ClinicalMonitoringService,
    private cdr: ChangeDetectorRef

  ) {}

  ngOnInit() {
    this.fetchNotifications();
    // Rafraîchissement automatique
    setInterval(() => this.fetchNotifications(), 5000);
  }

  fetchNotifications() {
    this.notifService.getRecentNotifications().subscribe({
      next: (data) => {
        // IMPORTANT: On ne prend que ce qui n'est pas encore acquitté
        this.notifications = data.filter((n: any) => !n.acknowledged);
      }
    });
  }

  // ✅ ACQUITTER TOUT D'UN COUP ET REMETTRE À ZÉRO
  acknowledgeAll(event: Event) {
    event.stopPropagation();

    Swal.fire({
      title: 'Clear all notifications?',
      text: `You are about to archive ${this.notifications.length} alerts.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Yes, clear all'
    }).then((result) => {
      if (result.isConfirmed) {

        // On appelle le service (assurez-vous que le service appelle l'endpoint global)
        this.clinicalService.acknowledgeAllAlerts('global').subscribe({
          next: () => {
            // 🌟 CRUCIAL : On vide la liste locale immédiatement
            this.notifications = [];

            // On force la détection de changement pour remettre le badge à 0
            this.cdr.detectChanges();

            Swal.fire({
              toast: true,
              position: 'top-end',
              icon: 'success',
              title: 'All alerts cleared from database',
              showConfirmButton: false,
              timer: 2000
            });
          },
          error: (err) => {
            Swal.fire('Error', 'Could not clear database alerts', 'error');
          }
        });
      }
    });
  }
  // ✅ ACQUITTER UNE SEULE ALERTE (Décrémente de 1)
  acknowledgeAlert(event: Event, notif: any) {
    event.stopPropagation();
    this.clinicalService.acknowledgeAlert(notif.id).subscribe({
      next: () => {
        // En filtrant, la longueur change et le badge se met à jour
        this.notifications = this.notifications.filter(n => n.id !== notif.id);
      }
    });
  }
}
