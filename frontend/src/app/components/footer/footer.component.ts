import { booleanAttribute, Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css'
})
export class FooterComponent {

  // Solo la línea final, sin los enlaces que se muestran en la portada
  @Input({ transform: booleanAttribute }) compact = false;

  scrollToTop() {
    window.scrollTo(0, 0); 
  }

  scrollToSpecialities() {
    document.getElementById('custom-cards')?.scrollIntoView({ behavior: 'smooth' });
  }
}
