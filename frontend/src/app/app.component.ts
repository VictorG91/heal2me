import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SpecialityService } from './services/speciality.service';
import { ISpeciality } from './interfaces/ispeciality';

import * as AOS from 'aos';
import { CookiesPopupComponent } from './components/cookies-popup/cookies-popup.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, CookiesPopupComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'heal2me';

  ngOnInit(){
    AOS.init({
      duration: 500,
      once: true,
      disable: () => window.matchMedia('(prefers-reduced-motion: reduce)').matches
    });
    window.addEventListener('load', AOS.refresh)
  }

}
