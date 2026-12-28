import { Component, ElementRef, inject, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, FormControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import Swal from 'sweetalert2';
import { LoginComponent } from '../login/login.component';
import { LOGIN_DIALOG_CONFIG } from '../login/login-dialog.config';
import { DoctorService } from '../../services/doctor.service';
import { SpecialityService } from '../../services/speciality.service';
import { UserService } from '../../services/user.service';
import { CcaaregionService } from '../../services/ccaaregion.service';
import { ISpeciality } from '../../interfaces/ispeciality';
import { IRegion } from '../../interfaces/iregion';
import { IProvince } from '../../interfaces/iprovince';
import { IDoctorSignUp } from '../../interfaces/idoctor-sign-up';
import { IUserSignUp } from '../../interfaces/iuser-sign-up';

const MAX_SPECIALITIES = 3;
const NOT_BLANK = Validators.pattern(/\S/);

function today(): string {
    // El formato sueco es el mismo que usa <input type="date">: aaaa-mm-dd
    return new Date().toLocaleDateString('sv-SE');
}

function notInFuture(control: AbstractControl): ValidationErrors | null {
    return control.value && control.value > today() ? { future: true } : null;
}

@Component({
    selector: 'app-signup-form',
    standalone: true,
    imports: [ReactiveFormsModule],
    templateUrl: './signup-form.component.html',
    styleUrls: ['../account-dialog.css', './signup-form.component.css']
})
export class SignupFormComponent implements OnInit {

    private fb = inject(NonNullableFormBuilder);
    private dialogRef = inject<MatDialogRef<SignupFormComponent>>(MatDialogRef);
    private dialog = inject(MatDialog);
    private host: ElementRef<HTMLElement> = inject(ElementRef);
    private doctorService = inject(DoctorService);
    private specialityService = inject(SpecialityService);
    private userService = inject(UserService);
    private ccaaRegion = inject(CcaaregionService);

    readonly maxSpecialities = MAX_SPECIALITIES;
    readonly today = today();

    readonly personalFields = [
        { name: 'name', label: 'Nombre', type: 'text', autocomplete: 'given-name', placeholder: '' },
        { name: 'last_name', label: 'Apellidos', type: 'text', autocomplete: 'family-name', placeholder: '' },
        { name: 'dni', label: 'DNI', type: 'text', autocomplete: 'off', placeholder: '12345678A' },
        { name: 'birthday', label: 'Fecha de nacimiento', type: 'date', autocomplete: 'bday', placeholder: '' },
        { name: 'phone', label: 'Móvil', type: 'tel', autocomplete: 'tel-national', placeholder: '600123456' },
        { name: 'email', label: 'Correo electrónico', type: 'email', autocomplete: 'email', placeholder: 'nombre@correo.com' }
    ];

    signUpForm = this.fb.group({
        name: ['', [Validators.required, NOT_BLANK, Validators.maxLength(50)]],
        last_name: ['', [Validators.required, NOT_BLANK, Validators.maxLength(50)]],
        dni: ['', [Validators.required, Validators.pattern(/^\d{8}[A-Za-z]$/)]],
        birthday: ['', [Validators.required, notInFuture]],
        phone: ['', [Validators.required, Validators.pattern(/^[67]\d{8}$/)]],
        email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
        password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
        medical_reg: ['', [Validators.required, Validators.pattern(/^\d{3,9}$/)]],
        photo: ['', [Validators.required, Validators.pattern(/^https?:\/\/\S+$/), Validators.maxLength(255)]],
        region: ['', Validators.required],
        province: ['', Validators.required],
        biography: ['', [Validators.required, NOT_BLANK, Validators.maxLength(250)]],
        specialities: new FormControl<ISpeciality[]>([], {
            nonNullable: true,
            validators: [Validators.required, Validators.maxLength(MAX_SPECIALITIES)]
        })
    });

    isDoctorSignUp = false;
    isPasswordVisible = false;
    isSaving = false;
    formError = '';
    arrSpecialities: ISpeciality[] = [];
    arrRegions: IRegion[] = [];
    arrProvincesByRegion: IProvince[] = [];

    constructor() {
        this.setDoctorSignUp(false);
        this.signUpForm.controls.region.valueChanges.subscribe(name => this.loadProvinces(name));
    }

    async ngOnInit(): Promise<void> {
        try {
            [this.arrSpecialities, this.arrRegions] = await Promise.all([
                this.specialityService.getAll(),
                this.ccaaRegion.getAllRegions()
            ]);
        } catch {
            this.formError = 'No se han podido cargar las especialidades y las provincias. Inténtalo más tarde.';
        }
    }

    /** Los campos de doctor se desactivan para un paciente: así ni se validan ni se envían. */
    setDoctorSignUp(isDoctor: boolean): void {
        this.isDoctorSignUp = isDoctor;
        const { medical_reg, photo, region, province, biography, specialities } = this.signUpForm.controls;

        for (const control of [medical_reg, photo, region, province, biography, specialities]) {
            if (isDoctor) {
                control.enable({ emitEvent: false });
            } else {
                control.disable({ emitEvent: false });
            }
        }
    }

    private async loadProvinces(regionName: string): Promise<void> {
        // La provincia elegida era de la comunidad anterior
        this.signUpForm.controls.province.reset();
        this.arrProvincesByRegion = [];

        const region = this.arrRegions.find(r => r.nombre === regionName);
        if (!region) {
            return;
        }
        try {
            const provinces = await this.ccaaRegion.getProvincesByRegion(region.id);
            if (this.signUpForm.controls.region.value === regionName) {
                this.arrProvincesByRegion = provinces;
            }
        } catch {
            this.formError = 'No se han podido cargar las provincias. Inténtalo más tarde.';
        }
    }

    isSelected(speciality: ISpeciality): boolean {
        return this.signUpForm.controls.specialities.value.includes(speciality);
    }

    toggleSpeciality(speciality: ISpeciality): void {
        const control = this.signUpForm.controls.specialities;
        control.setValue(this.isSelected(speciality)
            ? control.value.filter(s => s !== speciality)
            : [...control.value, speciality]);
        control.markAsTouched();
    }

    /** Mensaje de error de un campo, o vacío si es válido o aún no se ha tocado. */
    errorOf(name: string): string {
        const control = this.signUpForm.get(name);
        if (!control?.touched || !control.errors) {
            return '';
        }
        const errors = control.errors;

        if (errors['required']) {
            return name === 'specialities' ? 'Elige al menos una especialidad' : 'Campo obligatorio';
        }
        if (errors['taken']) {
            return name === 'dni' ? 'Este DNI ya está registrado' : 'Este número de colegiado ya está registrado';
        }
        if (errors['future']) {
            return 'La fecha no puede ser futura';
        }
        if (name === 'password') {
            return 'Debe tener entre 8 y 72 caracteres';
        }
        if (errors['maxlength']) {
            return `Máximo ${errors['maxlength'].requiredLength} caracteres`;
        }

        const formats: Record<string, string> = {
            dni: 'Deben ser 8 números y una letra',
            phone: 'Debe ser un móvil de 9 cifras que empiece por 6 o 7',
            email: 'Escribe un correo válido',
            medical_reg: 'Debe tener entre 3 y 9 cifras',
            photo: 'Escribe una dirección que empiece por http:// o https://'
        };
        return formats[name] ?? 'Campo obligatorio';
    }

    async submit(): Promise<void> {
        if (this.isSaving) {
            return;
        }
        this.formError = '';

        if (this.signUpForm.invalid) {
            this.signUpForm.markAllAsTouched();
            this.focusFirstError();
            return;
        }

        this.isSaving = true;
        try {
            if (this.isDoctorSignUp) {
                await this.doctorService.createDoctor(this.signUpForm.value as unknown as IDoctorSignUp);
            } else {
                await this.userService.createUser(this.signUpForm.value as unknown as IUserSignUp);
            }
        } catch (err) {
            this.showServerError(err as HttpErrorResponse);
            return;
        } finally {
            this.isSaving = false;
        }

        this.closeModal();
        await this.showSuccess();
    }

    private async showSuccess(): Promise<void> {
        if (this.isDoctorSignUp) {
            await Swal.fire({
                icon: 'success',
                title: 'Solicitud recibida',
                text: 'Podrás iniciar sesión cuando un administrador apruebe tu alta.',
                confirmButtonText: 'Entendido'
            });
            return;
        }

        const result = await Swal.fire({
            icon: 'success',
            title: '¡Cuenta creada!',
            text: 'Ya puedes iniciar sesión.',
            confirmButtonText: 'Iniciar sesión'
        });
        if (result.isConfirmed) {
            this.openLoginModal();
        }
    }

    private showServerError(err: HttpErrorResponse): void {
        const detail: string = err.error?.detail ?? '';

        if (err.status === 409 && detail.includes('DNI')) {
            this.markAsTaken('dni');
        } else if (err.status === 409 && detail.includes('colegiado')) {
            this.markAsTaken('medical_reg');
        } else if (err.status === 400) {
            this.formError = 'Hay datos no válidos. Revísalos e inténtalo de nuevo.';
        } else {
            this.formError = 'No se ha podido completar el registro. Inténtalo más tarde.';
        }
    }

    private markAsTaken(name: 'dni' | 'medical_reg'): void {
        // El error desaparece solo en cuanto se cambia el campo
        this.signUpForm.controls[name].setErrors({ taken: true });
        this.signUpForm.controls[name].markAsTouched();
        this.focusFirstError();
    }

    private focusFirstError(): void {
        // Se espera a que Angular pinte los errores
        setTimeout(() => this.host.nativeElement
            .querySelector<HTMLElement>('input.ng-invalid, select.ng-invalid, textarea.ng-invalid, .specialities.invalid input')
            ?.focus());
    }

    closeModal(): void {
        this.dialogRef.close();
    }

    openLoginModal(): void {
        this.dialog.closeAll();
        this.dialog.open(LoginComponent, LOGIN_DIALOG_CONFIG);
    }
}
