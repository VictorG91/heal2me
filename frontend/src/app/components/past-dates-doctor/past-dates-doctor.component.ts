import { Component, inject, Input } from '@angular/core';
import { IAppointment } from '../../interfaces/iappointment';
import { AppointmentService } from '../../services/appointment.service';
import { IDoctor } from '../../interfaces/idoctor';
import { CommonModule } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { AppointmentDetailsDialogComponent } from '../modals/appointment-details-dialog/appointment-details-dialog.component';
import { PastDateDetailsComponent } from '../modals/past-date-details/past-date-details.component';

@Component({
  selector: 'app-past-dates-doctor',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule],
  templateUrl: './past-dates-doctor.component.html',
  styleUrl: './past-dates-doctor.component.css'
})
export class PastDatesDoctorComponent {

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
          this.arrAppointments = await this.appointmentService.getAllByDoctorAndPastAppointments(this.doctor.dni);
  
          this.arrAppointments.sort((a, b) => new Date(b.appointments_date).getTime() - new Date(a.appointments_date).getTime());
      } catch (err) {
          console.error('Error al conectar a la API:', err);
      } finally {
        this.isLoaded = true;
      }
    }

    openAppointmentDetails(appointment: IAppointment): void {
      const dialogRef = this.dialog.open(PastDateDetailsComponent, {
        width: '1100px',
        data: appointment
      });

      dialogRef.afterClosed().subscribe(result => {
        if (result && result.action === 'cancel') {
          this.ngOnInit();
        }
      });
    }
}
