import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { KIDNEYLAND_USER_STORAGE_KEY } from '../constants';
import { LoginRequest, RegisterRequest, User } from '../models/user.model';
import { ToastService } from './toast.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = environment.apiUrl;

  private userSignal = signal<User | null>(this.loadFromStorage());

  readonly currentUser = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => this.userSignal() !== null);

  constructor(
    private http: HttpClient,
    private router: Router,
    private toast: ToastService,
  ) {}

  private loadFromStorage(): User | null {
    try {
      const raw = sessionStorage.getItem(KIDNEYLAND_USER_STORAGE_KEY);
      return raw ? (JSON.parse(raw) as User) : null;
    } catch {
      return null;
    }
  }

  setSession(user: User | null): void {
    this.userSignal.set(user);
    if (user) {
      sessionStorage.setItem(KIDNEYLAND_USER_STORAGE_KEY, JSON.stringify(user));
    } else {
      sessionStorage.removeItem(KIDNEYLAND_USER_STORAGE_KEY);
    }
  }

  login(body: LoginRequest): Observable<User> {
    return this.http.post<User>(`${this.api}/users/login`, body).pipe(
      tap({
        next: (u) => {
          console.log('Login Response User:', u);
          this.setSession(u);
          this.toast.success(`Bienvenue, ${u.username} !`);
          void this.router.navigate(['/dashboard']);
        },
      }),
    );
  }

  register(body: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${this.api}/users`, body).pipe(
      tap({
        next: (u) => {
          this.setSession(u);
          this.toast.success('Compte créé. Vous êtes connecté.');
          void this.router.navigate(['/dashboard']);
        },
      }),
    );
  }

  logout(): void {
    this.setSession(null);
    this.toast.success('Déconnexion effectuée.');
    void this.router.navigate(['/auth']);
  }
}
