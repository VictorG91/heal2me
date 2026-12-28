import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { IRegion } from '../../interfaces/iregion';
import { IProvince } from '../../interfaces/iprovince';
import { SpecialityService } from '../../services/speciality.service';
import { UserService } from '../../services/user.service';
import { CcaaregionService } from '../../services/ccaaregion.service';
import { ActivatedRoute } from '@angular/router';
import { IUser } from '../../interfaces/iuser';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
    selector: 'app-edit-user-form',
    standalone: true,
    imports: [ReactiveFormsModule],
    templateUrl: './edit-user-form.component.html',
    styleUrl: './edit-user-form.component.css'
})
export class EditUserFormComponent {

    editForm!: FormGroup;
    arrRegions: IRegion[] = [];
    arrProvincesByRegion: IProvince[] = [];
    dni: string = "";
    user!: IUser;

    hide = true;
    hideShow = false;
    specialityService = inject(SpecialityService);
    userService = inject(UserService);
    ccaaRegion = inject(CcaaregionService);
    activateRoute = inject(ActivatedRoute);
    alert = inject(MatSnackBar);


    constructor(private dialogRef: MatDialogRef<EditUserFormComponent>) {
    }

    async ngOnInit() {
        this.dni = localStorage.getItem('dni') || "";
        if (this.dni !== "") {
            this.user = await this.userService.getUserByDni(this.dni);
            this.editForm = new FormGroup({
                id: new FormControl(this.user.id),
                birthday: new FormControl(this.user.birthday, [Validators.required]),
                phone: new FormControl(this.user.phone, [Validators.required, Validators.pattern(/^[76]{1}[0-9]{8}$/)]),
                email: new FormControl(this.user.email, [Validators.required, Validators.pattern(/^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/)]),
            }, []);
        }
    }

    toggleVisibility(): void {
        this.hide = !this.hide;
        this.hideShow = !this.hide;
    }

    async getDataForm() {
        const userEdit: IUser = this.editForm.value;
        userEdit.name = this.user.name;
        userEdit.last_name = this.user.last_name;
        try {
            const response = await this.userService.updateUser(this.user.id, userEdit);
            
            this.editForm.reset();
            this.closeModal();
            this.alert.open('Usuario actualizado correctamente', 'Cerrar', 
                { duration: 3000, 
                panelClass: ['app-notification-success'],  
                horizontalPosition: 'center', 
                verticalPosition: 'top'  });
        } catch (err) {
            console.error('Error al actualizar el usuario', err)
            this.alert.open('Error al actualizar el usuario', 'Cerrar', 
                { duration: 3000, 
                panelClass: ['app-notification-success'],  
                horizontalPosition: 'center', 
                verticalPosition: 'top'  });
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
