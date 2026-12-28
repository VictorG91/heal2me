import { CommonModule } from '@angular/common';
import { Component, inject, Inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatDividerModule } from '@angular/material/divider';
import { MatTableModule } from '@angular/material/table';
import { IAppointment } from '../../../interfaces/iappointment';
import { PastDateDetailsComponent } from '../past-date-details/past-date-details.component';

@Component({
  selector: 'app-appointments-dialog',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatDialogModule, MatDividerModule],
  templateUrl: './appointments-dialog.component.html',
  styleUrl: './appointments-dialog.component.css'
})
export class AppointmentsDialogComponent {

  displayedColumns: string[] = ['date', 'speciality', 'status'];
  dialog = inject(MatDialog);

  constructor(
    public dialogRef: MatDialogRef<AppointmentsDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { appointments: IAppointment[] }
  ) {}

  closeDialog(): void {
    this.dialogRef.close();
  }

      openAppointmentDetails(appointment: IAppointment): void {
        const dialogRef = this.dialog.open(PastDateDetailsComponent, {
          width: '1100px',
          data: appointment
        });
  
        dialogRef.afterClosed().subscribe(result => {
          if (result && result.action === 'cancel') {
          }
        });
      }
}
