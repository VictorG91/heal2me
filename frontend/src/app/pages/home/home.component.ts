import { Component, inject } from '@angular/core';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { FooterComponent } from "../../components/footer/footer.component";
import { ISpeciality } from '../../interfaces/ispeciality';
import { SpecialityService } from '../../services/speciality.service';

import { ActivatedRoute, RouterLink } from '@angular/router';
import { CookiesPopupComponent } from '../../components/cookies-popup/cookies-popup.component';
import { RatingsCarrouselComponent } from "../../components/ratings-carrousel/ratings-carrousel.component";
import { AppointmentService } from '../../services/appointment.service';
import { DoctorService } from '../../services/doctor.service';
import { UserService } from '../../services/user.service';
import { CountUpModule } from 'ngx-countup';


@Component({
    selector: 'app-home',
    standalone: true,
    imports: [NavbarComponent, FooterComponent, RouterLink, RatingsCarrouselComponent, CountUpModule],
    templateUrl: './home.component.html',
    styleUrl: './home.component.css'
})
export class HomeComponent {

    specialitiesService = inject(SpecialityService);
    appointmentService = inject(AppointmentService);
    doctorService = inject(DoctorService);
    userService = inject(UserService);
    activatedRoute = inject(ActivatedRoute);


    arrSpecialities: ISpeciality[] = [];
    countDoctor: number = 0;
    countUser: number = 0;
    countAppointments: number = 0;


    async ngOnInit(): Promise<void> {
        this.getSpecilities();
        this.getCounts();
    }

    async getSpecilities(): Promise<void> {
        try {
            this.arrSpecialities = await this.specialitiesService.getAll();
            // Desde el panel del paciente se llega con /home#especialidades
            if (this.activatedRoute.snapshot.fragment === 'especialidades') {
                setTimeout(() => this.scrollToSpecialities());
            }
        } catch (err) {
            console.error('Error al cargar los datos:', err);
        }
    }

    scrollToSpecialities() {
        document.getElementById('custom-cards')?.scrollIntoView({ behavior: 'smooth' });
    }

    scrollToTop() {
        window.scrollTo(0, 0); 
    }

    async getCounts(): Promise<void>{
        try{
            this.countAppointments = await this.appointmentService.getCountAppointments();
            this.countDoctor = await this.doctorService.getCountDoctors();
            this.countUser = await this.userService.getCountUsers();
        }catch(err){
            console.error('Error al cargar los datos:', err);
        }
    }
}
