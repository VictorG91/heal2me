import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { IAppointment } from '../../../interfaces/iappointment';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card'; 
import { MatDividerModule } from '@angular/material/divider';

@Component({
  selector: 'app-report-details-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule, MatCardModule, MatDividerModule],
  templateUrl: './report-details-dialog.component.html',
  styleUrl: './report-details-dialog.component.css'
})
export class ReportDetailsDialogComponent {

    constructor(
      public dialogRef: MatDialogRef<ReportDetailsDialogComponent>,
      @Inject(MAT_DIALOG_DATA) public data: IAppointment
    ) {}
  
    closeDialog(): void {
      this.dialogRef.close();
    }
}
