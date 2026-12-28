import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { AppointmentService } from '../../services/appointment.service';
import { IAppointment } from '../../interfaces/iappointment';
import { CommonModule } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { AppointmentDetailsDialogComponent } from '../modals/appointment-details-dialog/appointment-details-dialog.component';
import { IUser } from '../../interfaces/iuser';

@Component({
  selector: 'app-future-dates-list',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule],
  templateUrl: './future-dates-list.component.html',
  styleUrl: './future-dates-list.component.css',
})
export class FutureDatesListComponent {
  appointmentService = inject(AppointmentService);
  arrAppointments: IAppointment[] = [];
  isLoaded = false;
  dialog = inject(MatDialog);

  @Input() user!: IUser;
  @Output() loaded = new EventEmitter<IAppointment[]>();

  constructor() {
    this.arrAppointments = [];
  }

  async ngOnInit(): Promise<void> {
    try {
      this.arrAppointments =
        await this.appointmentService.getAllByUserAndFutureAppointments(this.user.dni);
      this.arrAppointments.forEach((appointment) => {
        appointment.appointments_date = new Date(appointment.appointments_date);
      });
      this.arrAppointments.sort(
        (a, b) => a.appointments_date.getTime() - b.appointments_date.getTime()
      );
      this.loaded.emit(this.arrAppointments);
    } catch (err) {
      console.error('Error al cargar las citas:', err);
    } finally {
      this.isLoaded = true;
    }
  }

  openAppointmentDetails(appointment: IAppointment): void {
    const dialogRef = this.dialog.open(AppointmentDetailsDialogComponent, {
      width: '400px',
      data: appointment,
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result && result.action === 'cancel' || 'update') {
        this.ngOnInit();
      }
    });
  }
}
