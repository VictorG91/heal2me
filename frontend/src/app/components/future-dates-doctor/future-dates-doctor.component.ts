import { CommonModule } from '@angular/common';
import { Component, inject, Input } from '@angular/core';
import { AppointmentService } from '../../services/appointment.service';
import { IAppointment } from '../../interfaces/iappointment';
import { IDoctor } from '../../interfaces/idoctor';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { AppointmentDetailsDialogComponent } from '../modals/appointment-details-dialog/appointment-details-dialog.component';

@Component({
  selector: 'app-future-dates-doctor',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule],
  templateUrl: './future-dates-doctor.component.html',
  styleUrl: './future-dates-doctor.component.css'
})
export class FutureDatesDoctorComponent {

  appointmentService = inject(AppointmentService);
  arrAppointments : IAppointment [] = [];
  isLoaded = false;
  dialog = inject(MatDialog);

  @Input() doctor!: IDoctor;

  constructor(){
    this.arrAppointments = [];
  }
  
  async ngOnInit(): Promise<void> {
    try {
        this.arrAppointments = await this.appointmentService.getAllByDoctorAndPostAppointments(this.doctor.dni);

        this.arrAppointments.sort((a, b) => new Date(a.appointments_date).getTime() - new Date(b.appointments_date).getTime());
        
    } catch (err) {

    } finally {

      this.isLoaded = true;

    }
  }

  openAppointmentDetails(appointment: IAppointment): void {
    const dialogRef = this.dialog.open(AppointmentDetailsDialogComponent, {
      width: '400px',
      data: appointment
    });
  
    dialogRef.afterClosed().subscribe(result => {
      if (result && result.action === 'cancel' || 'update') {
        this.ngOnInit();
      }
    });
  }
}
