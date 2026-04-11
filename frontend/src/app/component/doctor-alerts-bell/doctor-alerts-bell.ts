import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { ClinicalMonitoringService } from '../../service/clinical-monitoring/clinical-monitoring';
// @ts-ignore
import Swal from 'sweetalert2';

@Component({
  selector: 'app-doctor-alerts',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './doctor-alerts-bell.html',
  styleUrls: ['./doctor-alerts-bell.css']
})
export class DoctorAlertsBellComponent implements OnInit, OnDestroy {
  activeAlerts: any[] = [];
  unreadCount: number = 0;
  private stompClient: Client | null = null;

  // 🎵 INITIALISATION DE L'AUDIO
  private alertSound = new Audio('assets/sounds/emergency-alert.mp3');

  constructor(
    private clinicalService: ClinicalMonitoringService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {
    this.alertSound.load(); // Précharge le son
  }

  ngOnInit() {
    this.loadInitialAlerts();
    this.connectToAlertsWebSocket();
    this.requestNotificationPermission(); // 🌟 Demande l'autorisation au navigateur
  }

  // 🌟 NOUVEAU : Demander l'autorisation d'envoyer des notifications OS (Windows/Mac)
  requestNotificationPermission() {
    if ('Notification' in window) {
      if (Notification.permission !== 'granted' && Notification.permission !== 'denied') {
        Notification.requestPermission().then(permission => {
          if (permission === 'granted') {
            console.log('Notifications système autorisées par le docteur.');
          }
        });
      }
    }
  }

  loadInitialAlerts() {
    this.clinicalService.getActiveAlerts().subscribe(data => {
      this.activeAlerts = data.filter((a: any) => a.acknowledged === false || a.isAcknowledged === false);
      this.unreadCount = this.activeAlerts.length;
    });
  }

  connectToAlertsWebSocket() {
    const serverUrl = 'http://localhost:8082/ws-monitoring';

    this.stompClient = new Client({
      webSocketFactory: () => new SockJS(serverUrl),
      reconnectDelay: 5000,
    });

    this.stompClient.onConnect = () => {

      // Écoute les NOUVELLES alertes
      this.stompClient?.subscribe('/topic/doctor-alerts', (message) => {
        if (message.body) {
          const newAlert = JSON.parse(message.body);
          this.activeAlerts.unshift(newAlert);
          this.unreadCount = this.activeAlerts.length;

          // 1. Jouer le son
          this.playAlertSound();

          // 🌟 2. NOUVEAU : Déclencher la notification Windows/Mac (Arrière-plan)
          this.triggerSystemNotification(newAlert);

          // 3. Afficher l'alerte visuelle sur la page (Premier plan)
          Swal.fire({
            toast: true, position: 'top-end', icon: 'warning',
            title: `New Emergency: Patient ${newAlert.patientId}`,
            text: `Room ${newAlert.roomNumber} - ${newAlert.department}`,
            showConfirmButton: false, timer: 6000
          });

          this.cdr.detectChanges();
        }
      });

      // Écoute les alertes TRAITÉES par un autre docteur
      this.stompClient?.subscribe('/topic/doctor-alerts/updates', (message) => {
        if (message.body) {
          const updatedAlert = JSON.parse(message.body);
          this.activeAlerts = this.activeAlerts.filter(a => a.id !== updatedAlert.id);
          this.unreadCount = this.activeAlerts.length;
          this.cdr.detectChanges();
        }
      });
    };

    this.stompClient.activate();
  }

  // 🌟 NOUVEAU : Méthode pour créer la notification système
  triggerSystemNotification(alert: any) {
    if ('Notification' in window && Notification.permission === 'granted') {
      const notification = new Notification(`🚨 CRITICAL: Patient ${alert.patientId}`, {
        body: `Abnormal vitals in ${alert.department} - Room ${alert.roomNumber}. Immediate action required.`,
        requireInteraction: true // L'alerte reste à l'écran jusqu'à ce que le docteur clique dessus
      });

      // Si le docteur clique sur la notification (ex: en bas à droite de son écran)
      notification.onclick = () => {
        window.focus(); // Ramène le navigateur au premier plan
        this.viewPatientDetails(alert.patientId); // L'emmène sur le dossier du patient
        notification.close();
      };
    }
  }

  // 🎵 Méthode pour jouer le son
  playAlertSound() {
    this.alertSound.currentTime = 0;
    this.alertSound.play().catch(error => {
      console.warn('Lecture audio bloquée par le navigateur.', error);
    });
  }

  // Navigation vers le dossier
  viewPatientDetails(patientId: string) {
    this.router.navigate(['/patient/details', patientId]);
  }

  // Traitement de l'alerte
  acknowledge(alertId: string, event: Event) {
    Swal.fire({
      title: 'Resolve Alert?',
      text: "Did you treat this patient's abnormal vitals?",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#28a745',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, resolved'
    }).then((result: any) => {
      if (result.isConfirmed) {

        this.clinicalService.acknowledgeAlert(alertId).subscribe({
          next: () => {
            this.activeAlerts = this.activeAlerts.filter(a => a.id !== alertId);
            this.unreadCount = this.activeAlerts.length;
            this.cdr.detectChanges();

            Swal.fire({
              toast: true, position: 'top-end', icon: 'success',
              title: 'Alert successfully resolved.',
              showConfirmButton: false, timer: 3000
            });
          },
          error: () => Swal.fire('Error', 'Could not resolve the alert.', 'error')
        });

      }
    });
  }
  // 🌟 NOUVEAU : Traiter TOUTES les alertes en une seule fois
  acknowledgeAll() {
    // S'il n'y a pas d'alerte, on ne fait rien
    if (this.activeAlerts.length === 0) return;

    Swal.fire({
      title: 'Resolve ALL Alerts?',
      text: `Are you sure you want to mark all ${this.activeAlerts.length} active emergencies as resolved?`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, Resolve All'
    }).then((result: any) => {
      if (result.isConfirmed) {

        // On récupère tous les IDs des alertes actuellement affichées
        const alertIds = this.activeAlerts.map(a => a.id);

        // Option 1 : Si votre backend a une route spéciale pour traiter par liste d'IDs
        // Option 2 : On boucle sur la méthode classique (Ce que je fais ici pour assurer la compatibilité)

        let completedRequests = 0;

        alertIds.forEach(id => {
          this.clinicalService.acknowledgeAlert(id).subscribe({
            next: () => {
              completedRequests++;
              // Quand on a traité la dernière alerte de la boucle
              if (completedRequests === alertIds.length) {
                this.activeAlerts = []; // On vide la liste locale
                this.unreadCount = 0;
                this.cdr.detectChanges();

                Swal.fire({
                  toast: true, position: 'top-end', icon: 'success',
                  title: 'All alerts successfully resolved.',
                  showConfirmButton: false, timer: 3000
                });
              }
            },
            error: () => {
              console.error(`Failed to acknowledge alert ${id}`);
            }
          });
        });

      }
    });
  }

  ngOnDestroy() {
    if (this.stompClient) this.stompClient.deactivate();
  }
}
