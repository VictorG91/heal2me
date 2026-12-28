import { CommonModule } from '@angular/common';
import { Component, inject, Inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { IAppointment } from '../../../interfaces/iappointment';
import { AppointmentBookingService } from '../../../services/appointment-booking.service';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { RequestAppointmentDialogComponent } from '../request-appointment-dialog/request-appointment-dialog.component';

@Component({
  selector: 'app-appointment-details-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule,  MatButtonModule, MatIconModule, MatCardModule, MatDividerModule],
  templateUrl: './appointment-details-dialog.component.html',
  styleUrl: './appointment-details-dialog.component.css'
})
export class AppointmentDetailsDialogComponent {

  dialog = inject(MatDialog);
  bookingService = inject(AppointmentBookingService);

  constructor(
    public dialogRef: MatDialogRef<AppointmentDetailsDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: IAppointment
  ) {}

  closeDialog(): void {
    this.dialogRef.close();
  }


  cancelAppointment(): void {
    const confirmDialog = this.dialog.open(ConfirmDialogComponent, {
      width: '350px',
      data: {message: '¿Estás seguro de que deseas anular esta cita?'}
    })

    confirmDialog.afterClosed().subscribe(async result => {
      if (result && await this.bookingService.cancel(this.data.id)) {
        this.dialogRef.close({ action: 'cancel', appointmentId: this.data.id });
      }
    });
  }

  editAppointment(): void {
    const editDialog = this.dialog.open(RequestAppointmentDialogComponent, {
      width: '400px',
      data: { appointment: this.data, doctor: this.data.doctor, user: this.data.user }
    });
  
    editDialog.afterClosed().subscribe(async result => {
      if (result?.action === 'update' && await this.bookingService.update(result.appointment)) {
        this.dialogRef.close({ action: 'update', appointment: result.appointment });
      }
    });
  }
}
