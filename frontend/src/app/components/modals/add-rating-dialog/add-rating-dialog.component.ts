import { Component, inject, Inject, Input } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { IDoctor } from '../../../interfaces/idoctor';
import { IUser } from '../../../interfaces/iuser';
import { IRating } from '../../../interfaces/irating';
import { RatingService } from '../../../services/rating.service';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDividerModule } from '@angular/material/divider';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-add-rating-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule, MatDividerModule],
  templateUrl: './add-rating-dialog.component.html',
  styleUrl: './add-rating-dialog.component.css'
})
export class AddRatingDialogComponent {

    type: string = "Añadir";
    ratingForm: FormGroup;
    rating!: IRating;
    ratingService = inject(RatingService);
    alert = inject(MatSnackBar);

    constructor(private dialogRef: MatDialogRef<AddRatingDialogComponent>,
        @Inject(MAT_DIALOG_DATA) public data: {doctor: IDoctor, user: IUser}){
        this.ratingForm = new FormGroup({
            rating: new FormControl(null, [Validators.required]),
            feedback: new FormControl(null, [Validators.required])
        });
        
    }

    async ngOnInit(){
        this.rating = await this.ratingService.getRatingByUserAndDoctor(this.data.doctor.dni, this.data.user.dni);
        if (this.rating) {
            this.ratingForm = new FormGroup({
                id: new FormControl(this.rating.id, []),
                rating: new FormControl(this.rating.rating, [Validators.required]),
                feedback: new FormControl(this.rating.feedback, [Validators.required])
            });
        }
    }

    async getDataForm(){
        const ratingNew: IRating = this.ratingForm.value;
        if (ratingNew.id) {
            ratingNew.doctor = this.data.doctor;
            ratingNew.user = this.data.user;
            const response = await this.ratingService.updateRating(ratingNew.id, ratingNew);
            this.onCancel();
            this.alert.open('Reseña actualizada correctamente', 'Cerrar', 
                { duration: 3000, 
                panelClass: ['app-notification-success'],  
                horizontalPosition: 'center', 
                verticalPosition: 'top'  });
        } else {
            ratingNew.doctor = this.data.doctor;
            ratingNew.user = this.data.user;
            const response = await this.ratingService.addRating(this.data.user.dni, this.data.doctor.dni, ratingNew);
            this.onCancel();
            this.alert.open('Reseña creada correctamente', 'Cerrar', 
                { duration: 3000, 
                panelClass: ['app-notification-success'],  
                horizontalPosition: 'center', 
                verticalPosition: 'top'  });
        }
    }

    checkControl(formControlName: string, validador: string): boolean | undefined {
        return this.ratingForm.get(formControlName)?.hasError(validador) &&
            this.ratingForm.get(formControlName)?.touched;
    }

    onCancel():void{
        this.dialogRef.close();
    }

}
