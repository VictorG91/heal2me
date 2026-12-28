import { Component, Inject, inject } from '@angular/core';
import { IAppointment } from '../../../interfaces/iappointment';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AppointmentService } from '../../../services/appointment.service';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-edit-medical-report',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatCardModule, MatDividerModule, FormsModule, MatDialogModule],
  templateUrl: './edit-medical-report.component.html',
  styleUrl: './edit-medical-report.component.css'
})
export class EditMedicalReportComponent {

  alert = inject(MatSnackBar);
  appointmentService = inject(AppointmentService);
  updatedReport: string;

  constructor(
    public dialogRef: MatDialogRef<EditMedicalReportComponent>,
    @Inject(MAT_DIALOG_DATA) public data: IAppointment
  ) {
    this.updatedReport = data.report; 
  }

  saveReport(): void {
    const updatedAppointment: IAppointment = {
      ...this.data, 
      report: this.updatedReport
    };
  
    this.appointmentService.updateAppointment(this.data.id, updatedAppointment)
      .then(() => {
        this.alert.open('Informe actualizado con éxito', 'Cerrar', 
          { duration: 3000, 
          panelClass: ['app-notification-success'],  
          horizontalPosition: 'center', 
          verticalPosition: 'top'  });
        this.dialogRef.close(this.updatedReport);
      })
      .catch(() => {
        this.alert.open('Error al actualizar el informe', 'Cerrar', 
          { duration: 3000, 
          panelClass: ['app-notification-error'],  
          horizontalPosition: 'center', 
          verticalPosition: 'top'  });
      });
  }

  closeDialog(): void {
    this.dialogRef.close();
  }
}
