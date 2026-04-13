import { Component, OnInit, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { JsonPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AppointmentsApiService } from '../../core/services/appointments-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CollaborationApiService } from '../../core/services/collaboration-api.service';
import { HospitalizationApiService } from '../../core/services/hospitalization-api.service';
import { PatientsApiService } from '../../core/services/patients-api.service';
import { TreatmentsApiService } from '../../core/services/treatments-api.service';
import { UsersApiService } from '../../core/services/users-api.service';
import { ToastService } from '../../core/services/toast.service';
import { Appointment } from '../../core/models/appointment.model';
import { User } from '../../core/models/user.model';
import { Patient } from '../../core/models/patient.model';
import { HospitalizationRecord } from '../../core/models/hospitalization.model';
import { Treatment } from '../../core/models/treatment.model';
import { ContextualComment } from '../../core/models/comment.model';
import { FeignPatientDemoPayload } from '../../core/models/interop-demo.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-demo',
  standalone: true,
  imports: [RouterLink, FormsModule, JsonPipe],
  templateUrl: './demo.component.html',
  styleUrl: './demo.component.scss',
})
export class DemoComponent implements OnInit {
  /** Exposé au template pour afficher l’URL de la Gateway. */
  readonly environment = environment;

  private http = inject(HttpClient);
  private usersApi = inject(UsersApiService);
  private patientsApi = inject(PatientsApiService);
  private appointmentsApi = inject(AppointmentsApiService);
  private collaborationApi = inject(CollaborationApiService);
  private hospitalizationApi = inject(HospitalizationApiService);
  private treatmentsApi = inject(TreatmentsApiService);
  auth = inject(AuthService);
  private toast = inject(ToastService);

  users: User[] = [];
  patients: Patient[] = [];
  appointments: Appointment[] = [];
  comments: ContextualComment[] = [];
  hospitalizations: HospitalizationRecord[] = [];
  treatments: Treatment[] = [];

  loading = false;

  /** Inter-service demos */
  feignPatientId = '1';
  feignResult: FeignPatientDemoPayload | null = null;
  feignError: string | null = null;
  externalHttpSnippet: string | null = null;
  externalHttpError: string | null = null;

  ngOnInit(): void {
    this.reloadAll();
  }

  reloadAll(): void {
    this.loading = true;
    let pending = 6;
    const done = (): void => {
      pending--;
      if (pending <= 0) {
        this.loading = false;
      }
    };

    this.usersApi.list().subscribe({
      next: (u) => (this.users = u),
      error: () => (this.users = []),
      complete: () => done(),
    });
    this.patientsApi.list().subscribe({
      next: (p) => (this.patients = p),
      error: () => (this.patients = []),
      complete: () => done(),
    });
    this.appointmentsApi.list().subscribe({
      next: (a) => (this.appointments = a),
      error: () => (this.appointments = []),
      complete: () => done(),
    });
    this.collaborationApi.listAllForDemo().subscribe({
      next: (c) => (this.comments = c),
      error: () => (this.comments = []),
      complete: () => done(),
    });
    this.hospitalizationApi.list().subscribe({
      next: (h) => (this.hospitalizations = h),
      error: () => (this.hospitalizations = []),
      complete: () => done(),
    });
    this.treatmentsApi.list().subscribe({
      next: (t) => (this.treatments = t),
      error: () => (this.treatments = []),
      complete: () => done(),
    });
  }

  /** Hospitalization → Patient-Service (OpenFeign + Eureka), response shows the hop. */
  runFeignDemo(): void {
    const id = Number(this.feignPatientId.trim());
    if (Number.isNaN(id) || id < 1) {
      this.toast.error('Entrez un id patient numérique valide.');
      return;
    }
    this.feignResult = null;
    this.feignError = null;
    this.http.get<FeignPatientDemoPayload>(`${environment.apiUrl}/hospitalizations/demo/feign/patient/${id}`).subscribe({
      next: (r) => {
        this.feignResult = r;
        this.toast.success('Appel Feign réussi — voir le panneau « Communication ».');
      },
      error: (e) => {
        this.feignError = e?.error?.message ?? String(e?.message ?? 'Erreur');
        this.toast.error('Échec de l’appel Feign (patient introuvable ou service arrêté).');
      },
    });
  }

  /** Rendezvous-Service → Internet (RestTemplate), unrelated DB but shows outbound HTTP. */
  runExternalHttpDemo(): void {
    this.externalHttpSnippet = null;
    this.externalHttpError = null;
    const url = `${environment.apiUrl}/rendezvous-service/api/appointments/test-communication`;
    this.http.get(url, { responseType: 'text' }).subscribe({
      next: (t) => {
        this.externalHttpSnippet = t.length > 400 ? t.slice(0, 400) + '…' : t;
        this.toast.success('Rendez-vous-service a joint un API externe (voir extrait).');
      },
      error: (e) => {
        this.externalHttpError = e?.error?.message ?? String(e?.message ?? 'Erreur');
      },
    });
  }
}
