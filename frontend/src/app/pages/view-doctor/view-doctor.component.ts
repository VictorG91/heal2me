import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AvatarComponent } from '../../components/avatar/avatar.component';
import { IDoctor } from '../../interfaces/idoctor';
import { DoctorService } from '../../services/doctor.service';
import { RatingService } from '../../services/rating.service';
import { NgxStarsModule } from 'ngx-stars';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from '../../components/footer/footer.component';
import { RequestAppointmentDialogComponent } from '../../components/modals/request-appointment-dialog/request-appointment-dialog.component';
import { IUser } from '../../interfaces/iuser';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { AppointmentBookingService } from '../../services/appointment-booking.service';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { UserService } from '../../services/user.service';

@Component({
    selector: 'app-view-doctor',
    standalone: true,
    imports: [AvatarComponent, NgxStarsModule, RouterLink, NavbarComponent, FooterComponent, MatDialogModule, MatButtonModule, MatMenuModule],
    templateUrl: './view-doctor.component.html',
    styleUrl: './view-doctor.component.css'
})
export class ViewDoctorComponent {

    activatedRoute = inject(ActivatedRoute);
    doctorService = inject(DoctorService);
    ratingService = inject(RatingService);
    doctorChoosed?: IDoctor;
    specialityChoosed = '';
    isLoaded: boolean = true;
    dialog = inject(MatDialog);
    bookingService = inject(AppointmentBookingService);
    userService = inject(UserService);
    role!: string;

    user!: IUser;

    constructor() { 
        this.role = localStorage.getItem('role') || "";

    }

    async ngOnInit() {
        this.activatedRoute.params.subscribe(async (params: any) => {
            let doctorChoosedId: number = params.idDoctor;
            try {
                const doctor = await this.doctorService.getById(doctorChoosedId);
                doctor.averageRating = await this.ratingService.getAverageByDoctor(doctor.dni);
                doctor.countRatings = await this.ratingService.getCountByDoctor(doctor.dni);
                this.doctorChoosed = doctor;
            } catch (error) {
                console.error('Error al llamar a la API:', error);
            } finally {
                this.isLoaded = false;
            }
        })
        this.activatedRoute.queryParams.subscribe(params => {
            this.specialityChoosed = params['speciality'] ?? '';
        });
    }

    openRequestAppointmentDialog(doctor: IDoctor, user: IUser, speciality: string): void {
    
        const dialogRef = this.dialog.open(RequestAppointmentDialogComponent, {
            width: '400px',
            data: { doctor, user, speciality }
        });
        
        dialogRef.afterClosed().subscribe(async result => {
            if (result?.action === 'created' && await this.bookingService.create(result.appointment)) {
                this.ngOnInit();
            }
        });
    }


}
