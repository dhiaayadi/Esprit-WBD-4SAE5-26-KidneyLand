import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router'; // 👈 Ajout de RouterLinkActive
import { CommonModule } from '@angular/common'; 

@Component({
  selector: 'app-side-bar',
  standalone: true,
  imports: [
    RouterLink,
    RouterLinkActive, // 👈 Ajouté dans le tableau des imports
    CommonModule
  ],
  templateUrl: './side-bar.html',
  styleUrl: './side-bar.css',
  host: {'class': 'side-bar'}
})
export class SideBar {

  // Cette variable mémorise le nom du menu actuellement déroulé
  menuOuvert: string = '';

  // Fonction déclenchée au clic sur un menu principal
  toggleMenu(menu: string) {
    if (this.menuOuvert === menu) {
      // Si on clique sur le menu déjà ouvert, on le ferme
      this.menuOuvert = ''; 
    } else {
      // Sinon, on l'ouvre (et ça ferme automatiquement les autres)
      this.menuOuvert = menu; 
    }
  }

}