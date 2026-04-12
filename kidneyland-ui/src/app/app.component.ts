import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AppToastsComponent } from './shared/app-toasts.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, AppToastsComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {
  title = 'KidneyLand';
}
