import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink], 
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent {

  // ✅ CORRECTION 1 : La variable qui manquait
  isDashboardOpen: boolean = false;

  // ✅ CORRECTION 2 : La fonction qui manquait
  toggleDashboard() {
    this.isDashboardOpen = !this.isDashboardOpen;
  }
}