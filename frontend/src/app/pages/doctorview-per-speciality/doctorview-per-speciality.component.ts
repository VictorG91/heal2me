import { Component, inject } from '@angular/core';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from '../../components/footer/footer.component';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AvatarComponent } from '../../components/avatar/avatar.component';
import { IDoctor } from '../../interfaces/idoctor';
import { DoctorService } from '../../services/doctor.service';
import { RatingService } from '../../services/rating.service';
import { SearchDoctorbyProvinceComponent } from "../../components/search-doctorby-province/search-doctorby-province.component";
import { NgxStarsModule } from 'ngx-stars';
import { RequestAppointmentDialogComponent } from '../../components/modals/request-appointment-dialog/request-appointment-dialog.component';
import { UserService } from '../../services/user.service';
import { MatDialog } from '@angular/material/dialog';
import { AppointmentBookingService } from '../../services/appointment-booking.service';
import { IUser } from '../../interfaces/iuser';

@Component({
    selector: 'app-doctorview-per-speciality',
    standalone: true,
    imports: [AvatarComponent, NavbarComponent, FooterComponent, SearchDoctorbyProvinceComponent, RouterLink, NgxStarsModule],
    templateUrl: './doctorview-per-speciality.component.html',
    styleUrl: './doctorview-per-speciality.component.css'
})
export class DoctorviewPerSpecialityComponent {

    activatedRoute = inject(ActivatedRoute);
    doctorService = inject(DoctorService);
    ratingService = inject(RatingService);
    specialitiesChoosed: string = "";
    arrDoctorsBySpecialities: IDoctor[] = [];
    userService = inject(UserService);
    bookingService = inject(AppointmentBookingService);
    dialog = inject(MatDialog);
    role!: string;

    isLoading = true;
    searchText = "";

    user!: IUser;

    constructor(){
        this.role = localStorage.getItem('role') || "";
    }

    // Se filtra siempre sobre la lista completa, sin distinguir mayúsculas ni tildes
    get filteredDoctors(): IDoctor[] {
        const search = this.normalize(this.searchText);
        return this.arrDoctorsBySpecialities.filter(({ province, region }) =>
            this.normalize(province).includes(search) || this.normalize(region).includes(search));
    }

    ngOnInit() {
        this.activatedRoute.params.subscribe(({ speciality }) => {
            this.specialitiesChoosed = speciality;
            this.loadDoctors();
        });
    }

    private async loadDoctors(): Promise<void> {
        this.isLoading = true;
        try {
            const doctors = await this.doctorService.getBySpeciality(this.specialitiesChoosed);
            await Promise.all(doctors.map(async doctor => {
                [doctor.averageRating, doctor.countRatings] = await Promise.all([
                    this.ratingService.getAverageByDoctor(doctor.dni),
                    this.ratingService.getCountByDoctor(doctor.dni)
                ]);
            }));
            this.arrDoctorsBySpecialities = doctors;
        } catch (error) {
            console.error("Error al cargar los doctores:", error);
        } finally {
            this.isLoading = false;
        }
    }

    private normalize(text?: string): string {
        return (text ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
    }

    openRequestAppointmentDialog(doctor: IDoctor, user: IUser, speciality: string): void {

        const dialogRef = this.dialog.open(RequestAppointmentDialogComponent, {
            width: '400px',
            data: { doctor, user, speciality }
        });
        
        dialogRef.afterClosed().subscribe(async result => {
            if (result?.action === 'created' && await this.bookingService.create(result.appointment)) {
                this.loadDoctors();
            }
        });
    }

}
