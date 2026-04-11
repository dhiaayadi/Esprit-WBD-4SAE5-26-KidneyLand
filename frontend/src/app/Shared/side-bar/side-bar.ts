import { Component } from '@angular/core';
import {RouterLink, RouterLinkActive} from '@angular/router';

@Component({
  selector: 'app-side-bar',
  imports: [
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './side-bar.html',
  styleUrl: './side-bar.css',
  host: {'class': 'side-bar'}
})
export class SideBar {

}
