import { Component, Inject } from '@angular/core';
import { IUser } from '../../../interfaces/iuser';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatCardModule } from '@angular/material/card';

@Component({
  selector: 'app-patient-details-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule, MatCardModule, MatDividerModule],
  templateUrl: './patient-details-dialog.component.html',
  styleUrl: './patient-details-dialog.component.css'
})
export class PatientDetailsDialogComponent {

      constructor(
        public dialogRef: MatDialogRef<PatientDetailsDialogComponent>,
        @Inject(MAT_DIALOG_DATA) public data: IUser
      ) {}
    
      closeDialog(): void {
        this.dialogRef.close();
      }
    
}
