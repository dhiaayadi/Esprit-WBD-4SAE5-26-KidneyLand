import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AppointmentsApiService } from '../../core/services/appointments-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CollaborationApiService } from '../../core/services/collaboration-api.service';
import { HospitalizationApiService } from '../../core/services/hospitalization-api.service';
import { PatientsApiService } from '../../core/services/patients-api.service';
import { TreatmentsApiService } from '../../core/services/treatments-api.service';
import { ToastService } from '../../core/services/toast.service';
import { Appointment } from '../../core/models/appointment.model';
import { CommentCreateRequest, ContextualComment } from '../../core/models/comment.model';
import { Patient } from '../../core/models/patient.model';
import { HospitalizationRecord } from '../../core/models/hospitalization.model';
import { Treatment } from '../../core/models/treatment.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private appointmentsApi = inject(AppointmentsApiService);
  private collaborationApi = inject(CollaborationApiService);
  private patientsApi = inject(PatientsApiService);
  private hospitalizationApi = inject(HospitalizationApiService);
  private treatmentsApi = inject(TreatmentsApiService);
  auth = inject(AuthService);
  private toast = inject(ToastService);

  patients: Patient[] = [];
  patientForm: Patient = { firstName: '', lastName: '', email: '', phoneNumber: '' };

  appointments: Appointment[] = [];
  selected: Appointment | null = null;
  comments: ContextualComment[] = [];
  unreadMentions = 0;

  editingId: number | null = null;
  form: Appointment = this.emptyForm();

  newComment = '';
  mentionDoctorIdsInput = '';

  /** Patient choisi pour enchaîner RDV → hospitalisation → traitement */
  workflowPatient: Patient | null = null;

  /** Si l’utilisateur choisit de ne pas commenter avant l’hospitalisation */
  collaborationSkipped = false;

  hospitalForm: Partial<HospitalizationRecord> = {
    departmentName: 'Nephrology',
    departmentType: 'Dialysis',
    bedNumber: '12',
    reason: 'Admission après parcours clinique',
  };

  treatmentForm: Partial<Treatment> = {
    medicationName: 'Epoetin alfa',
    dosage: '4000 UI',
    frequency: '3 fois par semaine',
  };

  ngOnInit(): void {
    const today = new Date().toISOString().slice(0, 10);
    this.treatmentForm = { ...this.treatmentForm, startDate: today };
    this.refreshPatients();
    this.refreshAppointments();
    this.refreshUnread();
  }

  emptyForm(): Appointment {
    const u = this.auth.currentUser();
    const p = this.workflowPatient;
    return {
      dateRendezVous: '',
      nomPatient: p ? `${p.firstName} ${p.lastName}`.trim() : u?.username ?? '',
      contact: p?.email ?? u?.email ?? '',
      type: 'Consultation',
      statut: 'EN_ATTENTE',
      patientId: p?.id ?? null,
      userId: u?.id ?? null,
    };
  }

  refreshPatients(): void {
    this.patientsApi.list().subscribe({
      next: (list) => {
        this.patients = list;
        if (this.workflowPatient?.id != null) {
          const found = list.find((x) => x.id === this.workflowPatient!.id);
          if (found) {
            this.workflowPatient = found;
          }
        }
      },
      error: () => {},
    });
  }

  savePatient(): void {
    if (!this.patientForm.firstName?.trim() || !this.patientForm.lastName?.trim() || !this.patientForm.email?.trim()) {
      this.toast.error('Prénom, nom et e-mail du patient sont requis.');
      return;
    }
    this.patientsApi.create(this.patientForm).subscribe({
      next: (saved) => {
        this.toast.success(`Patient enregistré (id ${saved.id}).`);
        this.workflowPatient = saved;
        this.patientForm = { firstName: '', lastName: '', email: '', phoneNumber: '' };
        this.form = this.emptyForm();
        this.collaborationSkipped = false;
        this.refreshPatients();
      },
    });
  }

  usePatient(p: Patient): void {
    this.workflowPatient = p;
    this.form = this.emptyForm();
    this.collaborationSkipped = false;
    this.toast.success(`Patient actif du parcours : ${p.firstName} ${p.lastName} (#${p.id}).`);
  }

  refreshAppointments(): void {
    this.appointmentsApi.list().subscribe({
      next: (list) => (this.appointments = list),
      error: () => {},
    });
  }

  refreshUnread(): void {
    this.collaborationApi.unreadMentionCount().subscribe({
      next: (n) => (this.unreadMentions = n),
      error: () => (this.unreadMentions = 0),
    });
  }

  selectRow(a: Appointment): void {
    this.selected = a;
    if (a.id != null) {
      this.loadComments(a.id);
    }
  }

  loadComments(appointmentId: number): void {
    this.collaborationApi.commentsByAppointment(appointmentId).subscribe({
      next: (c) => {
        this.comments = c;
      },
      error: () => {},
    });
  }

  /** Étape collaboration : commentaire sur le RDV sélectionné, ou « passer » */
  get collaborationOk(): boolean {
    return this.collaborationSkipped || (this.selected != null && this.comments.length > 0);
  }

  saveAppointment(): void {
    const payload = { ...this.form };
    if (this.workflowPatient?.id != null) {
      payload.patientId = this.workflowPatient.id;
      if (!payload.nomPatient?.trim()) {
        payload.nomPatient = `${this.workflowPatient.firstName} ${this.workflowPatient.lastName}`.trim();
      }
      if (!payload.contact?.trim()) {
        payload.contact = this.workflowPatient.email ?? '';
      }
    }
    if (this.editingId != null) {
      payload.id = this.editingId;
      this.appointmentsApi.update(this.editingId, payload).subscribe({
        next: () => {
          this.toast.success('Rendez-vous mis à jour.');
          this.cancelEdit();
          this.refreshAppointments();
          this.refreshUnread();
        },
        error: () => {},
      });
    } else {
      this.appointmentsApi.create(payload).subscribe({
        next: () => {
          this.toast.success('Rendez-vous créé.');
          this.form = this.emptyForm();
          this.refreshAppointments();
        },
        error: () => {},
      });
    }
  }

  edit(a: Appointment): void {
    this.editingId = a.id ?? null;
    this.form = {
      id: a.id,
      dateRendezVous: a.dateRendezVous ? String(a.dateRendezVous).slice(0, 16) : '',
      nomPatient: a.nomPatient,
      contact: a.contact,
      type: a.type,
      statut: a.statut,
      patientId: a.patientId ?? null,
      userId: a.userId,
    };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelEdit(): void {
    this.editingId = null;
    this.form = this.emptyForm();
  }

  delete(a: Appointment): void {
    if (a.id == null) {
      return;
    }
    if (!confirm('Supprimer ce rendez-vous ?')) {
      return;
    }
    this.appointmentsApi.delete(a.id).subscribe({
      next: () => {
        this.toast.success('Rendez-vous supprimé.');
        if (this.selected?.id === a.id) {
          this.selected = null;
          this.comments = [];
        }
        this.refreshAppointments();
      },
      error: () => {},
    });
  }

  submitComment(): void {
    if (!this.selected?.id || !this.newComment.trim()) {
      this.toast.error('Sélectionnez un RDV et saisissez un commentaire.');
      return;
    }
    const id = this.selected.id;
    const mentionedDoctorIds = this.mentionDoctorIdsInput
      .split(/[\s,;]+/)
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => Number(s))
      .filter((n) => !Number.isNaN(n));

    const body: CommentCreateRequest = {
      content: this.newComment.trim(),
      referenceType: 'APPOINTMENT',
      referenceId: String(id),
      medicalRecordId: id,
      mentionedDoctorIds,
    };

    this.collaborationApi.createComment(body).subscribe({
      next: () => {
        this.toast.success('Commentaire enregistré (Collaboration).');
        this.newComment = '';
        this.mentionDoctorIdsInput = '';
        this.loadComments(id);
        this.refreshUnread();
      },
      error: () => {},
    });
  }

  skipCollaboration(): void {
    this.collaborationSkipped = true;
    this.toast.success('Étape commentaire ignorée — vous pouvez poursuivre avec l’hospitalisation.');
  }

  patchComment(c: ContextualComment): void {
    const text = prompt('Nouveau contenu', c.content);
    if (text == null || !text.trim()) {
      return;
    }
    this.collaborationApi.updateComment(c.id, { content: text.trim() }).subscribe({
      next: () => {
        this.toast.success('Commentaire mis à jour.');
        if (this.selected?.id) {
          this.loadComments(this.selected.id);
        }
      },
      error: () => {},
    });
  }

  removeComment(c: ContextualComment): void {
    if (!confirm('Supprimer ce commentaire ?')) {
      return;
    }
    this.collaborationApi.deleteComment(c.id).subscribe({
      next: () => {
        this.toast.success('Commentaire supprimé.');
        if (this.selected?.id) {
          this.loadComments(this.selected.id);
        }
      },
      error: () => {},
    });
  }

  admitPatient(): void {
    if (!this.workflowPatient?.id) {
      this.toast.error('Créez ou sélectionnez un patient (étape 2) avant l’admission.');
      return;
    }
    if (!this.collaborationOk) {
      this.toast.error('Publiez un commentaire sur le RDV sélectionné, ou cliquez « Passer l’étape commentaire ».');
      return;
    }
    const dept = (this.hospitalForm.departmentName ?? '').trim();
    const bed = (this.hospitalForm.bedNumber ?? '').trim();
    if (!dept || !bed) {
      this.toast.error('Service / département et numéro de lit sont requis.');
      return;
    }
    const body: HospitalizationRecord = {
      patientId: String(this.workflowPatient.id),
      departmentName: dept,
      departmentType: this.hospitalForm.departmentType?.trim() || undefined,
      bedNumber: bed,
      reason: this.hospitalForm.reason?.trim() || undefined,
    };
    this.hospitalizationApi.admit(body).subscribe({
      next: () => {
        this.toast.success('Patient admis (Hospitalization-Service).');
      },
      error: () => {},
    });
  }

  saveTreatment(): void {
    const u = this.auth.currentUser();
    if (!this.workflowPatient?.id) {
      this.toast.error('Aucun patient actif pour le traitement.');
      return;
    }
    if (!u?.id) {
      this.toast.error('Session utilisateur invalide — reconnectez-vous.');
      return;
    }
    const med = (this.treatmentForm.medicationName ?? '').trim();
    if (!med) {
      this.toast.error('Le nom du médicament est requis.');
      return;
    }
    const body: Treatment = {
      patientId: String(this.workflowPatient.id),
      doctorId: String(u.id),
      medicationName: med,
      dosage: this.treatmentForm.dosage?.trim() || undefined,
      frequency: this.treatmentForm.frequency?.trim() || undefined,
      startDate: this.treatmentForm.startDate || undefined,
      endDate: this.treatmentForm.endDate || undefined,
    };
    this.treatmentsApi.create(body).subscribe({
      next: () => {
        this.toast.success('Traitement créé (MySQL kidney_treatment_db).');
      },
      error: () => {},
    });
  }
}
