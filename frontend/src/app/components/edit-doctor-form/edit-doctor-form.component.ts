import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { IDoctor } from '../../interfaces/idoctor';
import { IProvince } from '../../interfaces/iprovince';
import { IRegion } from '../../interfaces/iregion';
import { SpecialityService } from '../../services/speciality.service';
import { DoctorService } from '../../services/doctor.service';
import { CcaaregionService } from '../../services/ccaaregion.service';
import { ActivatedRoute } from '@angular/router';
import { MatDialogRef } from '@angular/material/dialog';
import { EditUserFormComponent } from '../edit-user-form/edit-user-form.component';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
    selector: 'app-edit-doctor-form',
    standalone: true,
    imports: [ReactiveFormsModule],
    templateUrl: './edit-doctor-form.component.html',
    styleUrl: './edit-doctor-form.component.css'
})
export class EditDoctorFormComponent {

    editForm!: FormGroup;
    arrRegions: IRegion[] = [];
    arrProvincesByRegion: IProvince[] = [];
    dni: string = "";
    doctor!: IDoctor;

    hide = true;
    hideShow = false;
    specialityService = inject(SpecialityService);
    doctorService = inject(DoctorService);
    ccaaRegion = inject(CcaaregionService);
    activateRoute = inject(ActivatedRoute);
    alert = inject(MatSnackBar);

    constructor(private dialogRef: MatDialogRef<EditDoctorFormComponent>) { }

    async ngOnInit() {
        this.getRegions();
        this.dni = localStorage.getItem('dni') || "";
        if (this.dni !== "") {
            this.doctor = await this.doctorService.getByDni(this.dni);
            this.editForm = new FormGroup({
                id: new FormControl(this.doctor.id),
                birthday: new FormControl(this.doctor.birthday, [Validators.required]),
                phone: new FormControl(this.doctor.phone, [Validators.required, Validators.pattern(/^[76]{1}[0-9]{8}$/)]),
                email: new FormControl(this.doctor.email, [Validators.required, Validators.pattern(/^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/)]),
                biography: new FormControl(this.doctor.biography, [Validators.required]),
                photo: new FormControl(this.doctor.photo, [Validators.required]),
                province: new FormControl(this.doctor.province, [Validators.required]),
                region: new FormControl(this.doctor.region,[Validators.required]),
                speciaalities: new FormControl(this.doctor.specialities)
            }, []);

            this.editForm.get('region')?.valueChanges.subscribe(regionName => {
                const selectedRegion = this.arrRegions.find(region => region.nombre === regionName);
                if (selectedRegion) {
                    this.getProvincesByRegion(selectedRegion.id);
                }
            });
        }
    }

    async getRegions(): Promise<void> {
        try {
            this.arrRegions = await this.ccaaRegion.getAllRegions();
        } catch (err) {

        }
    }

    async getProvincesByRegion(regionId: number): Promise<void> {
        if (regionId) {
            this.arrProvincesByRegion = await this.ccaaRegion.getProvincesByRegion(regionId);
            this.editForm.get('province')?.enable();
        } else {
            this.arrProvincesByRegion = [];
            this.editForm.get('province')?.disable();
        }
    }

    toggleVisibility(): void {
        this.hide = !this.hide;
        this.hideShow = !this.hide;
    }

    async getDataForm(){
        const doctorEdit: IDoctor = this.editForm.value;
        doctorEdit.name = this.doctor.name;
        doctorEdit.last_name = this.doctor.last_name;
        doctorEdit.specialities = this.doctor.specialities;
        try {
            const response = await this.doctorService.updateDoctor(this.doctor.id, doctorEdit);
            this.editForm.reset();
            this.closeModal();

            this.alert.open('Doctor actualizado correctamente', 'Cerrar', 
                { duration: 3000, 
                panelClass: ['app-notification-success'],  
                horizontalPosition: 'center', 
                verticalPosition: 'top'  });
        } catch (error) {
            console.error('Error al actualizar el usuario', error);
        }
    }

    checkControl(formControlName: string, validador: string): boolean | undefined {
        return this.editForm.get(formControlName)?.hasError(validador) &&
            this.editForm.get(formControlName)?.touched;
    }

    closeModal() {
        this.dialogRef.close();
    }
}
