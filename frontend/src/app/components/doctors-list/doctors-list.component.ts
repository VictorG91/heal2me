import { ChangeDetectorRef, Component, inject, Input, viewChild } from '@angular/core';
import { AvatarComponent } from '../avatar/avatar.component';
import { IDoctor } from '../../interfaces/idoctor';
import { UserService } from '../../services/user.service';
import { AppointmentService } from '../../services/appointment.service';
import { AppointmentBookingService } from '../../services/appointment-booking.service';
import { IAppointment } from '../../interfaces/iappointment';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { DoctorDetailsDialogComponent } from '../modals/doctor-details-dialog/doctor-details-dialog.component';
import { IUser } from '../../interfaces/iuser';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { RequestAppointmentDialogComponent } from '../modals/request-appointment-dialog/request-appointment-dialog.component';
import { AddRatingDialogComponent } from '../modals/add-rating-dialog/add-rating-dialog.component';

@Component({
  selector: 'app-doctors-list',
  standalone: true,
  imports: [AvatarComponent, CommonModule, MatDialogModule, MatButtonModule, MatMenuModule],
  templateUrl: './doctors-list.component.html',
  styleUrls: ['./doctors-list.component.css']
})
export class DoctorsListComponent {

    appointmentService = inject(AppointmentService);
    bookingService = inject(AppointmentBookingService);
    arrAppointments : IAppointment [] = [];
    uniqueDoctors: (IAppointment & { specialityName: string })[] = []; 
    isLoaded = false;
    dialog = inject(MatDialog);
    userService = inject(UserService);

    @Input() user!: IUser;

    readonly menuTrigger = viewChild.required(MatMenuTrigger);

    constructor(private cdr: ChangeDetectorRef){
      this.arrAppointments = [];
      this.uniqueDoctors = [];
    }

    async ngOnInit(): Promise<void> {
      try {
          this.arrAppointments = await this.appointmentService.getAllByUser(this.user.dni);
          
          this.uniqueDoctors = this.getUniqueDoctors(this.arrAppointments);
      } catch (err) {
          console.error('Error al conectar a la API:', err);
      } finally {
        this.isLoaded = true;
      }
  }

  private getUniqueDoctors(appointments: IAppointment[]): (IAppointment & { specialityName: string })[] {
    const doctorMap = new Map<number, IAppointment & { specialityName: string }>();

    appointments.forEach(appointment => {
        if (appointment.doctor && !doctorMap.has(appointment.doctor.id)) {
            doctorMap.set(appointment.doctor.id, {
                ...appointment,
                specialityName: appointment.doctor.specialities.length > 0 
                    ? appointment.doctor.specialities[0].name
                    : 'Sin especialidad'
            });
        }
    });

    return Array.from(doctorMap.values());
  }

    openDoctorDetails(doctor: IDoctor): void {

      const dialogRef = this.dialog.open(DoctorDetailsDialogComponent, {
        width: '80em',
        height: '30em',
        data: doctor
      });

      dialogRef.afterClosed().subscribe(() => {
        this.menuTrigger().focus();
      });
    }

    openAddRating(doctor: IDoctor, user: IUser): void{
        const dialogRef = this.dialog.open(AddRatingDialogComponent, {
            width: '370px',
            height: '',
            data: {doctor, user}
        })
    }

    openRequestAppointmentDialog(doctor: IDoctor, user: IUser, speciality: string): void {

      const dialogRef = this.dialog.open(RequestAppointmentDialogComponent, {
        width: '400px',
        data: { doctor, user, speciality }
      });
    
      dialogRef.afterClosed().subscribe(async result => {
        if (result?.action === 'created' && await this.bookingService.create(result.appointment)) {
          window.location.reload();
        }
      });
    }
    
    
}
