import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import emailjs from 'emailjs-com';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from '../../components/footer/footer.component';
import { RouterLink } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [FormsModule, NavbarComponent, FooterComponent, ReactiveFormsModule, RouterLink],
  templateUrl: './contact.component.html',
  styleUrl: './contact.component.css'
})
export class ContactComponent {
    
    alert = inject(MatSnackBar);

    userID = 'gHrFhDPv5zArAGFsO'; 

    contactForm: FormGroup;

    isCheckedTerms: boolean = false;

    constructor() {
    emailjs.init(this.userID);  

    this.contactForm = new FormGroup({
      full_name: new FormControl('', [Validators.required, Validators.minLength(5)]),
      email: new FormControl('', [Validators.required, Validators.email]),
      phone: new FormControl('',[Validators.required, Validators.minLength(7)]),
      message: new FormControl('', [Validators.required, Validators.minLength(30)])
    })

    }
    
  isChecked(){
    this.isCheckedTerms = !this.isCheckedTerms;
  }

  sendContactEmail(contactForm: any) {

    if (this.isCheckedTerms) {
      if(this.contactForm.valid){
        emailjs.send("service_7u3rlh7", "template_bsy4fog", {
          full_name: contactForm.value.full_name,
          email: contactForm.value.email,
          phone: contactForm.value.phone || "No proporcionado",
          message: contactForm.value.message
        })
        .then((response) => {
          this.alert.open('Correo enviado correctamente! Te contactaremos pronto.', 'Cerrar', 
            { duration: 3000, 
            panelClass: ['app-notification-success'],  
            horizontalPosition: 'center', 
            verticalPosition: 'top'  });
          this.contactForm.reset();
        })
        .catch((error) => {
          console.error('Error al enviar el correo al equipo de soporte:', error);
          this.alert.open('Hubo un error al enviar tu mensaje. Inténtalo nuevamente.', 'Cerrar', 
            { duration: 3000, 
            panelClass: ['app-notification-success'],  
            horizontalPosition: 'center', 
            verticalPosition: 'top'  });
        });
      }
    }

 }


 checkControl(formControlName: string, validador: string): boolean | undefined{
  return this.contactForm.get(formControlName)?.hasError(validador) &&
  this.contactForm.get(formControlName)?.touched;
}
}
