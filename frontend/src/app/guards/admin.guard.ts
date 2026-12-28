import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AccountDialogService } from '../services/account-dialog.service';
import { AuthService } from '../services/auth.service';

// Solo decide qué se enseña: quien impide de verdad el acceso a los datos es el servidor.
export const adminGuard: CanActivateFn = () => {
    if (inject(AuthService).isLoggedIn() && localStorage.getItem('role') === 'admin') {
        return true;
    }
    inject(AccountDialogService).openLogin(true);
    return inject(Router).createUrlTree(['/home']);
};
