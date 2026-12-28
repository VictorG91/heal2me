import { Component, inject } from '@angular/core';
import { RatingService } from '../../services/rating.service';
import { IDoctor } from '../../interfaces/idoctor';
import { DoctorService } from '../../services/doctor.service';
import { IRating } from '../../interfaces/irating';
import { NgxStarsModule } from 'ngx-stars';
import { MatDialogRef } from '@angular/material/dialog';
import { IUser } from '../../interfaces/iuser';
import { UserService } from '../../services/user.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-ratings-view',
  standalone: true,
  imports: [NgxStarsModule, CommonModule],
  templateUrl: './ratings-view.component.html',
  styleUrl: './ratings-view.component.css'
})
export class RatingsViewComponent {

    ratingServices = inject(RatingService);
    doctorService = inject(DoctorService);
    userService = inject(UserService);
    dniDoctor: string = "";
    dniUser: string = "";
    role: string = "";
    doctor!: IDoctor;
    user!: IUser;
    ratings!: IRating[];
    isLoaded: boolean = true;


    constructor(private dialogRef: MatDialogRef<RatingsViewComponent>){
        this.role = localStorage.getItem('role') || "";
        if(this.role === 'doctor'){
            this.dniDoctor = localStorage.getItem('dni') || "";
        } else {
            this.dniUser = localStorage.getItem('dni') || "";
        }
    }

    async ngOnInit(){
        try {
            if (this.role === 'doctor') {
                this.doctor = await this.doctorService.getByDni(this.dniDoctor);
                this.ratings = await this.ratingServices.getAllByDoctor(this.dniDoctor);
                this.doctor.countRatings = await this.ratingServices.getCountByDoctor(this.dniDoctor);
                this.doctor.averageRating = await this.ratingServices.getAverageByDoctor(this.dniDoctor);
                  
            } else {
                this.user = await this.userService.getUserByDni(this.dniUser);
                this.ratings = await this.ratingServices.getAllByUser(this.dniUser);
            }
        } catch (error) {
            console.error('Error al llamar a la API:', error);
        } finally {
            this.isLoaded = false;
        }
    }

    closeModal() {
        this.dialogRef.close();
    }


}
