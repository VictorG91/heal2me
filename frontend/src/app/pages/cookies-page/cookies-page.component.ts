import { Component } from '@angular/core';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from "../../components/footer/footer.component";

@Component({
  selector: 'app-cookies-page',
  standalone: true,
  imports: [NavbarComponent, FooterComponent],
  templateUrl: './cookies-page.component.html',
  styleUrl: './cookies-page.component.css'
})
export class CookiesPageComponent {

    email: string = 'heal2me.support@gmail.com';

}
