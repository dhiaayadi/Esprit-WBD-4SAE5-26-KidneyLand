import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AppointmentsApiService } from '../../core/services/appointments-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CollaborationApiService } from '../../core/services/collaboration-api.service';
import { ToastService } from '../../core/services/toast.service';
import { Appointment } from '../../core/models/appointment.model';
import { CommentCreateRequest, ContextualComment } from '../../core/models/comment.model';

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
  auth = inject(AuthService);
  private toast = inject(ToastService);

  appointments: Appointment[] = [];
  selected: Appointment | null = null;
  comments: ContextualComment[] = [];
  unreadMentions = 0;

  /** Formulaire RDV */
  editingId: number | null = null;
  form: Appointment = this.emptyForm();

  /** Collaboration */
  newComment = '';
  mentionDoctorIdsInput = '';

  ngOnInit(): void {
    this.refreshAppointments();
    this.refreshUnread();
  }

  emptyForm(): Appointment {
    const u = this.auth.currentUser();
    return {
      dateRendezVous: '',
      nomPatient: u?.username ?? '',
      contact: u?.email ?? '',
      type: 'Consultation',
      statut: 'EN_ATTENTE',
    };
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

  saveAppointment(): void {
    const payload = { ...this.form };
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
        this.toast.success('Commentaire / collaboration enregistré(e).');
        this.newComment = '';
        this.mentionDoctorIdsInput = '';
        this.loadComments(id);
        this.refreshUnread();
      },
      error: () => {},
    });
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
}
