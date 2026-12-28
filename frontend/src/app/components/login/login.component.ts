import { Component, ElementRef, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { SignupFormComponent } from '../signup-form/signup-form.component';
import { SIGNUP_DIALOG_CONFIG } from '../signup-form/signup-dialog.config';
import { AuthService } from '../../services/auth.service';

const DASHBOARDS = { admin: '/admin', doctor: '/doctor/dashboard', user: '/user/dashboard' };

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [ReactiveFormsModule],
    templateUrl: './login.component.html',
    styleUrls: ['../account-dialog.css', './login.component.css']
})
export class LoginComponent {

    private authService = inject(AuthService);
    private router = inject(Router);
    private dialog = inject(MatDialog);
    private dialogRef = inject<MatDialogRef<LoginComponent>>(MatDialogRef);
    private host: ElementRef<HTMLElement> = inject(ElementRef);

    readonly isAdminLogin: boolean = inject(MAT_DIALOG_DATA, { optional: true })?.isAdminLogin ?? false;

    loginForm = inject(NonNullableFormBuilder).group({
        dni: ['', [Validators.required, Validators.pattern(/\S/)]],
        password: ['', Validators.required]
    });

    isDoctorLogin = false;
    isPasswordVisible = false;
    isSending = false;
    errorMessage = '';

    setDoctorLogin(isDoctor: boolean): void {
        this.isDoctorLogin = isDoctor;
        this.errorMessage = '';
    }

    isMissing(name: 'dni' | 'password'): boolean {
        const control = this.loginForm.controls[name];
        return control.touched && control.invalid;
    }

    login(): void {
        if (this.isSending) {
            return;
        }
        this.errorMessage = '';

        if (this.loginForm.invalid) {
            this.loginForm.markAllAsTouched();
            this.focus('input.ng-invalid');
            return;
        }

        const dni = this.loginForm.controls.dni.value.trim();
        const password = this.loginForm.controls.password.value;
        const role = this.isAdminLogin ? 'admin' : this.isDoctorLogin ? 'doctor' : 'user';

        this.isSending = true;
        this.authService.login(dni, password, role).pipe(finalize(() => this.isSending = false)).subscribe({
            next: token => {
                localStorage.setItem('token', token);
                localStorage.setItem('dni', dni);
                localStorage.setItem('role', role);
                this.dialogRef.close(true);
                this.router.navigate([DASHBOARDS[role]]);
            },
            error: (err: HttpErrorResponse) => {
                this.errorMessage = this.messageFor(err);
                this.focus('#password');
            }
        });
    }

    private messageFor(err: HttpErrorResponse): string {
        const detail: string = err.error?.detail ?? '';

        if (err.status === 403 && (!detail || detail === 'Credenciales inválidas')) {
            return this.isAdminLogin
                ? 'El DNI o la contraseña no son correctos.'
                : 'El DNI o la contraseña no son correctos. Comprueba también si tu cuenta es de paciente o de doctor.';
        }
        if ((err.status === 403 || err.status === 429) && detail) {
            // El servidor explica el motivo: cuenta no disponible o demasiados intentos
            return detail;
        }
        return 'No se ha podido iniciar sesión. Inténtalo más tarde.';
    }

    private focus(selector: string): void {
        // Se espera a que Angular pinte los errores
        setTimeout(() => this.host.nativeElement.querySelector<HTMLElement>(selector)?.focus());
    }

    closeModal(): void {
        this.dialogRef.close();
    }

    openSignUpModal(): void {
        this.dialog.closeAll();
        this.dialog.open(SignupFormComponent, SIGNUP_DIALOG_CONFIG);
    }
}
