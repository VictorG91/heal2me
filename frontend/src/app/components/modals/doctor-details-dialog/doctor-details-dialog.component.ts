import { AvatarComponent } from '../../avatar/avatar.component';
import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card'; 
import { MatDividerModule } from '@angular/material/divider'; 

import { IDoctor } from '../../../interfaces/idoctor';

@Component({
  selector: 'app-doctor-details-dialog',
  standalone: true,
  imports: [AvatarComponent, CommonModule, MatDialogModule, MatButtonModule, MatIconModule, MatCardModule, MatDividerModule],
  templateUrl: './doctor-details-dialog.component.html',
  styleUrl: './doctor-details-dialog.component.css'
})
export class DoctorDetailsDialogComponent {

    constructor(
      public dialogRef: MatDialogRef<DoctorDetailsDialogComponent>,
      @Inject(MAT_DIALOG_DATA) public data: IDoctor
    ) {}
  
    closeDialog(): void {
      this.dialogRef.close();
    }
  
}
