import { inject, Injectable } from '@angular/core';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { LOGIN_DIALOG_CONFIG } from '../components/login/login-dialog.config';
import { SIGNUP_DIALOG_CONFIG } from '../components/signup-form/signup-dialog.config';

/** Abre el login y el registro. Se descargan al abrirlos, para que la primera página cargue antes. */
@Injectable({
  providedIn: 'root'
})
export class AccountDialogService {

  private dialog = inject(MatDialog);

  async openLogin(isAdminLogin = false): Promise<MatDialogRef<unknown, boolean>> {
    const { LoginComponent } = await import('../components/login/login.component');
    return this.dialog.open(LoginComponent, { ...LOGIN_DIALOG_CONFIG, data: { isAdminLogin } });
  }

  async openSignup(): Promise<void> {
    const { SignupFormComponent } = await import('../components/signup-form/signup-form.component');
    this.dialog.open(SignupFormComponent, SIGNUP_DIALOG_CONFIG);
  }
}
