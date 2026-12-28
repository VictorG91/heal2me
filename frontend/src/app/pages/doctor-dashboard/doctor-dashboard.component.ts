import { Component, inject, ViewEncapsulation } from '@angular/core';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { FooterComponent } from '../../components/footer/footer.component';
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';
import { AuthService } from '../../services/auth.service';
import { ActivatedRoute, Router } from '@angular/router';
import { DoctorService } from '../../services/doctor.service';
import { IDoctor } from '../../interfaces/idoctor';
import { FutureDatesDoctorComponent } from "../../components/future-dates-doctor/future-dates-doctor.component";
import { PatientsListComponent } from "../../components/patients-list/patients-list.component";
import { MatTabsModule } from '@angular/material/tabs'
import { TodayDatesDoctorComponent } from "../../components/today-dates-doctor/today-dates-doctor.component";
import { PastDatesDoctorComponent } from "../../components/past-dates-doctor/past-dates-doctor.component";
import { MatDialog } from '@angular/material/dialog';
import { EditDoctorFormComponent } from '../../components/edit-doctor-form/edit-doctor-form.component';
import { RatingsViewComponent } from '../../components/ratings-view/ratings-view.component';
import { DoctorDetailsDialogComponent } from '../../components/modals/doctor-details-dialog/doctor-details-dialog.component';

@Component({
    selector: 'app-doctor-dashboard',
    standalone: true,
    imports: [NavbarComponent, FooterComponent, DashboardHeaderComponent, FutureDatesDoctorComponent, PatientsListComponent, MatTabsModule, TodayDatesDoctorComponent, PastDatesDoctorComponent],
    templateUrl: './doctor-dashboard.component.html',
    styleUrl: './doctor-dashboard.component.css'
})
export class DoctorDashboardComponent {

    activatedRoute = inject(ActivatedRoute);
    authService = inject(AuthService);
    doctorService = inject(DoctorService);
    router = inject(Router);

    isLoaded: boolean = true;
    doctor?: IDoctor;
    dniDoctor!: any;



    async ngOnInit() {
        if (localStorage.getItem('role') === 'doctor') {
            if (localStorage.getItem('dni')) {
                this.dniDoctor = localStorage.getItem('dni');
                try {
                    this.doctor = await this.doctorService.getByDni(this.dniDoctor);
                } catch (error) {
                    console.error('Error al llamar a la API:', error);
                } finally {
                    this.isLoaded = false;
                }
            } else {
                this.router.navigate(['/home']);
            }
        } else {
            this.router.navigate(['/home']);
        }
    }
    constructor(private dialog: MatDialog) { }

    openEditFormModal() {
        const dialogRef = this.dialog.open(EditDoctorFormComponent, {
            width: "80vw",
            maxWidth: "600px",
            height: "90vh",
            maxHeight: "590px",
            panelClass: "custom-modal",
        });

        dialogRef.afterClosed().subscribe(result => {
            if (result) {
            }
            this.ngOnInit();
        });
    }

    openViewProfileModal(doctor: IDoctor) {
        const dialogRef = this.dialog.open(DoctorDetailsDialogComponent, {
            width: '80em',
            height: '30em',
            data: doctor
        });

        dialogRef.afterClosed().subscribe(result => {
            this.ngOnInit();
        });
    }

    openRatingsModal() {
        const dialogRef = this.dialog.open(RatingsViewComponent, {
            width: "80vw",
            maxWidth: "800px",
            height: "90vh",
            maxHeight: "800px",
            panelClass: "custom-modal",
        });

        dialogRef.afterClosed().subscribe(result => {

        });
    }

}
