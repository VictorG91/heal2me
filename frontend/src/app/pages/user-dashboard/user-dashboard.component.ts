import { Component, inject } from '@angular/core';
import { NavbarComponent } from "../../components/navbar/navbar.component";
import { FooterComponent } from '../../components/footer/footer.component';
import { FutureDatesListComponent } from "../../components/future-dates-list/future-dates-list.component";
import { UserReportsComponent } from '../../components/user-reports/user-reports.component';
import { DatePipe } from '@angular/common';
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';
import { IAppointment } from '../../interfaces/iappointment';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { IUser } from '../../interfaces/iuser';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { DoctorsListComponent } from "../../components/doctors-list/doctors-list.component";
import { EditUserFormComponent } from '../../components/edit-user-form/edit-user-form.component';
import { MatDialog } from '@angular/material/dialog';
import { RatingsViewComponent } from '../../components/ratings-view/ratings-view.component';
import { PatientDetailsDialogComponent } from '../../components/modals/patient-details-dialog/patient-details-dialog.component';

@Component({
    selector: 'app-user-dashboard',
    standalone: true,
    imports: [NavbarComponent, FooterComponent, FutureDatesListComponent, UserReportsComponent, DoctorsListComponent, DashboardHeaderComponent, DatePipe, RouterLink],
    templateUrl: './user-dashboard.component.html',
    styleUrl: './user-dashboard.component.css'
})
export class UserDashboardComponent {

    activatedRoute = inject(ActivatedRoute);
    authService = inject(AuthService);
    userService = inject(UserService);
    router = inject(Router);

    isLoaded: boolean = true;
    user?: IUser;
    appointments?: IAppointment[]; // Citas futuras, sin definir hasta que cargan
    dniUser!: any;


    constructor(private dialog: MatDialog) {

    }

    async ngOnInit() {
        if (localStorage.getItem('role') === 'user') {            
            if (localStorage.getItem('dni')) {
                this.dniUser = localStorage.getItem('dni');
                try {
                    this.user = await this.userService.getUserByDni(this.dniUser);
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

    // La lista llega ordenada por fecha e incluye las canceladas
    get nextAppointment(): IAppointment | undefined {
        return this.appointments?.find(({ status }) => status !== 'canceled');
    }

    openEditFormModal() {
        const dialogRef = this.dialog.open(EditUserFormComponent, {
            width: "80vw",
            maxWidth: "600px",
            height: "90vh",
            maxHeight: "350px",
            panelClass: "custom-modal",
        });

        dialogRef.afterClosed().subscribe(result => {
            if (result) {
            }
            this.ngOnInit();
        });
    }

    openViewProfileModal(user: IUser) {
        const dialogRef = this.dialog.open(PatientDetailsDialogComponent, {
            width: '80em',
            height: '25em',
            data: user
        });

        dialogRef.afterClosed().subscribe(result => {
            if (result) {
            }
            this.ngOnInit();
        });
    }

    scrollToBottom() {
        window.scrollTo(0, 1500);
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
            if (result) {
            }
        });
    }

}
