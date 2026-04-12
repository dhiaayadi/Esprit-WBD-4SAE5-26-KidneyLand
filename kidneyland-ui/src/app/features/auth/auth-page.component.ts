import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { LoginRequest, RegisterRequest } from '../../core/models/user.model';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './auth-page.component.html',
  styleUrl: './auth-page.component.scss',
})
export class AuthPageComponent {
  private auth = inject(AuthService);

  tab: 'login' | 'register' = 'login';

  loginModel: LoginRequest = { email: '', password: '' };
  registerModel: RegisterRequest = {
    username: '',
    email: '',
    password: '',
    role: 'USER',
  };

  submitLogin(): void {
    this.auth.login(this.loginModel).subscribe({ error: () => {} });
  }

  submitRegister(): void {
    this.auth.register(this.registerModel).subscribe({ error: () => {} });
  }
}
