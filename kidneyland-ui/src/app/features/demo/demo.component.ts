import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AppointmentsApiService } from '../../core/services/appointments-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CollaborationApiService } from '../../core/services/collaboration-api.service';
import { ToastService } from '../../core/services/toast.service';
import { UsersApiService, UserUpdatePayload } from '../../core/services/users-api.service';
import { Appointment } from '../../core/models/appointment.model';
import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-demo',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './demo.component.html',
  styleUrl: './demo.component.scss',
})
export class DemoComponent implements OnInit {
  private usersApi = inject(UsersApiService);
  private appointmentsApi = inject(AppointmentsApiService);
  private collaborationApi = inject(CollaborationApiService);
  auth = inject(AuthService);
  private toast = inject(ToastService);

  users: User[] = [];
  userEdit: UserUpdatePayload = {};
  selectedUserId: number | null = null;

  appointments: Appointment[] = [];
  searchPatient = '';
  searchStatut = 'CONFIRME';
  collabProbe = ''; // id RDV pour GET comments

  ngOnInit(): void {
    this.reloadUsers();
    this.reloadAppointments();
  }

  reloadUsers(): void {
    this.usersApi.list().subscribe({
      next: (u) => (this.users = u),
      error: () => {},
    });
  }

  reloadAppointments(): void {
    this.appointmentsApi.list().subscribe({
      next: (a) => (this.appointments = a),
      error: () => {},
    });
  }

  selectUser(u: User): void {
    this.selectedUserId = u.id;
    this.userEdit = { username: u.username, email: u.email, role: u.role };
  }

  saveUser(): void {
    if (this.selectedUserId == null) {
      return;
    }
    this.usersApi.update(this.selectedUserId, this.userEdit).subscribe({
      next: () => {
        this.toast.success('Utilisateur mis à jour (PUT /users/{id}).');
        this.reloadUsers();
      },
      error: () => {},
    });
  }

  deleteUser(u: User): void {
    if (!confirm(`Supprimer l’utilisateur #${u.id} ?`)) {
      return;
    }
    this.usersApi.delete(u.id).subscribe({
      next: () => {
        this.toast.success('Utilisateur supprimé.');
        if (this.selectedUserId === u.id) {
          this.selectedUserId = null;
          this.userEdit = {};
        }
        this.reloadUsers();
      },
      error: () => {},
    });
  }

  runSearchPatient(): void {
    this.appointmentsApi.byPatient(this.searchPatient.trim()).subscribe({
      next: (list) => {
        this.appointments = list;
        this.toast.success(`Recherche patient : ${list.length} résultat(s).`);
      },
      error: () => {},
    });
  }

  runSearchStatut(): void {
    this.appointmentsApi.byStatut(this.searchStatut.trim()).subscribe({
      next: (list) => {
        this.appointments = list;
        this.toast.success(`Recherche statut : ${list.length} résultat(s).`);
      },
      error: () => {},
    });
  }

  probeCollaboration(): void {
    const id = Number(this.collabProbe);
    if (Number.isNaN(id)) {
      this.toast.error('Entrez un id de rendez-vous numérique.');
      return;
    }
    this.collaborationApi.commentsByAppointment(id).subscribe({
      next: (c) => this.toast.success(`Collaboration : ${c.length} commentaire(s) pour RDV #${id}.`),
      error: () => {},
    });
  }
}
