import { TestBed } from '@angular/core/testing';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService } from '../../services/auth.service';

describe('LoginComponent', () => {
    let auth: jasmine.SpyObj<AuthService>;
    let dialogRef: jasmine.SpyObj<MatDialogRef<LoginComponent>>;
    let component: LoginComponent;

    beforeEach(() => {
        auth = jasmine.createSpyObj('AuthService', ['login']);
        dialogRef = jasmine.createSpyObj('MatDialogRef', ['close']);

        TestBed.configureTestingModule({
            imports: [LoginComponent],
            providers: [
                { provide: AuthService, useValue: auth },
                { provide: MatDialogRef, useValue: dialogRef },
                { provide: MatDialog, useValue: {} },
                { provide: Router, useValue: {} }
            ]
        });
        component = TestBed.createComponent(LoginComponent).componentInstance;
    });

    it('no llama al servidor con campos vacíos', () => {
        component.login();

        expect(auth.login).not.toHaveBeenCalled();
        expect(component.isMissing('dni')).toBeTrue();
    });

    it('con una contraseña incorrecta sigue abierto y lo explica', () => {
        auth.login.and.returnValue(throwError(() => ({ status: 403, error: { detail: 'Credenciales inválidas' } })));
        component.loginForm.setValue({ dni: '12345678A', password: 'incorrecta' });

        component.login();

        expect(dialogRef.close).not.toHaveBeenCalled();
        expect(component.errorMessage).toContain('no son correctos');
        expect(component.isSending).toBeFalse();
    });

    it('muestra el motivo que da el servidor', () => {
        auth.login.and.returnValue(throwError(() => ({ status: 429, error: { detail: 'Demasiados intentos' } })));
        component.loginForm.setValue({ dni: '12345678A', password: 'incorrecta' });

        component.login();

        expect(component.errorMessage).toBe('Demasiados intentos');
    });
});
