import { Component, Inject, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { IAppointment } from '../../../interfaces/iappointment';
import { AppointmentService } from '../../../services/appointment.service';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { EditMedicalReportComponent } from '../edit-medical-report/edit-medical-report.component';

@Component({
  selector: 'app-past-date-details',
  standalone: true,
  imports: [CommonModule, MatDialogModule,  MatButtonModule, MatIconModule, MatCardModule, MatDividerModule],
  templateUrl: './past-date-details.component.html',
  styleUrl: './past-date-details.component.css'
})
export class PastDateDetailsComponent {

    alert = inject(MatSnackBar);
    dialog = inject(MatDialog);
    appointmentService = inject(AppointmentService);
  
    constructor(
      public dialogRef: MatDialogRef<PastDateDetailsComponent>,
      @Inject(MAT_DIALOG_DATA) public data: IAppointment
    ) {}
  
    closeDialog(): void {
      this.dialogRef.close();
    }


    openEditDialog(): void {
    const dialogRef = this.dialog.open(EditMedicalReportComponent, {
      width: '600px',
      height: '500px',
      maxWidth: '90vw',
      maxHeight: '90vh',
      panelClass: 'custom-dialog-container',
      data: this.data
    });

    dialogRef.afterClosed().subscribe(updatedReport => {
      if (updatedReport !== undefined) {
        this.data.report = updatedReport;
      }
    });
  }
}
