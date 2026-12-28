import { Component, inject, Input, viewChild } from '@angular/core';
import { AppointmentService } from '../../services/appointment.service';
import { AppointmentBookingService } from '../../services/appointment-booking.service';
import { IAppointment } from '../../interfaces/iappointment';
import { IDoctor } from '../../interfaces/idoctor';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { PatientDetailsDialogComponent } from '../modals/patient-details-dialog/patient-details-dialog.component';
import { IUser } from '../../interfaces/iuser';
import { RequestAppointmentDialogComponent } from '../modals/request-appointment-dialog/request-appointment-dialog.component';
import { AppointmentsDialogComponent } from '../modals/appointments-dialog/appointments-dialog.component';

@Component({
  selector: 'app-patients-list',
  standalone: true,
  imports: [MatDialogModule, MatButtonModule, CommonModule, MatMenuModule],
  templateUrl: './patients-list.component.html',
  styleUrl: './patients-list.component.css'
})
export class PatientsListComponent {

  appointmentService = inject(AppointmentService);
  bookingService = inject(AppointmentBookingService);
  arrAppointments : IAppointment [] = [];
  uniquePatients : IAppointment [] = [];
  isLoaded = false;
  dialog = inject(MatDialog);
  
  @Input() doctor!: IDoctor;

  readonly menuTrigger = viewChild.required(MatMenuTrigger);

  constructor(){
    this.arrAppointments = [];
    this.uniquePatients = [];
  }

  async ngOnInit(): Promise<void> {
    try {
        this.arrAppointments = await this.appointmentService.getAllByDoctor(this.doctor.dni);
        
        this.uniquePatients = this.getUniquePatients(this.arrAppointments);
    } catch (err) {
        console.error('Error al conectar a la API:', err);
    } finally {
      this.isLoaded = true;
    }
  }
  
  private getUniquePatients(appointments: IAppointment[]) {
    const patientMap = new Map<number, IAppointment>();

    appointments.forEach(appointment => {
        if (appointment.user.id && !patientMap.has(appointment.user.id)) {
            patientMap.set(appointment.user.id, appointment);
        }
    });

    return Array.from(patientMap.values());
  }

  openPatientDetails(user: IUser): void {

    const dialogRef = this.dialog.open(PatientDetailsDialogComponent, {
      width: '80em',
      height: '25em',
      data: user
    });

    dialogRef.afterClosed().subscribe(() => {
      this.menuTrigger().focus();
    });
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

  openAppointmentsDialog(userId: number): void {
    const patientAppointments = this.arrAppointments
    .filter(app => app.user.id === userId)
    .sort((a, b) => new Date(b.appointments_date).getTime() - new Date(a.appointments_date).getTime());
    
    this.dialog.open(AppointmentsDialogComponent, {
      width: '600px',
      data: { appointments: patientAppointments }
    });
  }
}
