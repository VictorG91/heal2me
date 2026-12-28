import { Component } from '@angular/core';
import { AvatarComponent } from '../../components/avatar/avatar.component';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from '../../components/footer/footer.component';

@Component({
    selector: 'app-about-us',
    standalone: true,
    imports: [AvatarComponent, NavbarComponent, FooterComponent],
    templateUrl: './about-us.component.html',
    styleUrl: './about-us.component.css'
})
export class AboutUsComponent {

    // photo: ruta de una imagen en public/img. Vacía, se muestran las iniciales.
    readonly team = [
        {
            name: 'Victor García',
            photo: '',
            description: 'Soy un estudiante de Desarrollo de Aplicaciones Web con ganas de introducirme en el mundo laboral de la Programación. Resolutivo. Me encantan los retos lógicos. Tengo ganas de poner en práctica todos los conocimientos adquiridos durante el ciclo.',
            github: 'https://github.com/VictorG91',
            linkedin: 'https://es.linkedin.com/in/v%C3%ADctor-garc%C3%ADa-garc%C3%ADa-52234a182'
        },
        {
            name: 'Bruno Escobedo',
            photo: '',
            description: 'Soy un programador especializado en desarrollo web, con experiencia en Angular, TypeScript, HTML y CSS para crear interfaces dinámicas y atractivas. En el backend, trabajo con Node.js y Spring, lo que me permite desarrollar APIs robustas y escalables.',
            github: 'https://github.com/brunoescobedo',
            linkedin: 'https://es.linkedin.com/in/brunoescobedo'
        },
        {
            name: 'Daniel Villegas',
            photo: '',
            description: 'Soy un aprendiz de programación con conocimientos en Spring Boot, Angular, MySQL, PostgreSQL, Java, JavaScript, TypeScript, HTML y CSS. También manejo frameworks como Bootstrap. Me gusta seguir aprendiendo y mejorando mis habilidades, explorando nuevas tecnologías y practicando con proyectos.',
            github: 'https://github.com/DaniJarrus',
            linkedin: 'https://es.linkedin.com/in/daniel-villegas-mart%C3%ADnez'
        }
    ];
}
