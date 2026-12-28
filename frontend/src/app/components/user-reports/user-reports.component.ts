import { Component, inject, Input } from '@angular/core';
import { AppointmentService } from '../../services/appointment.service';
import { IAppointment } from '../../interfaces/iappointment';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { ReportDetailsDialogComponent } from '../modals/report-details-dialog/report-details-dialog.component';
import { IUser } from '../../interfaces/iuser';

@Component({
  selector: 'app-user-reports',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule],
  templateUrl: './user-reports.component.html',
  styleUrl: './user-reports.component.css'
})
export class UserReportsComponent {

        appointmentService = inject(AppointmentService);
        arrAppointments : IAppointment [] = [];
        isLoaded = false;
        dialog = inject(MatDialog);

        @Input() user!: IUser;
  
        constructor(){
          this.arrAppointments = [];
        }
        
        async ngOnInit(): Promise<void> {
          try {
              this.arrAppointments = await this.appointmentService.getAllByUserAndPastAppointments(this.user.dni);
              
              this.arrAppointments.forEach(appointments => {
                appointments.appointments_date = new Date(appointments.appointments_date);
            });
              this.arrAppointments.sort((a, b) => new Date(b.appointments_date).getTime() - new Date(a.appointments_date).getTime());
          } catch (err) {
              console.error('Error al conectar a la API:', err);
          } finally {
            this.isLoaded = true;
          }
      }
  
      openAppointmentDetails(appointment: IAppointment): void {
        this.dialog.open(ReportDetailsDialogComponent, {
          width: '400px',
          data: appointment
        });
      }
}
