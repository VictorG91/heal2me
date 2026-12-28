import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { inject } from '@angular/core';
import { AccountDialogService } from '../services/account-dialog.service';

export const authGuard: CanActivateFn = (route, state) => {

    const authService = inject(AuthService);
    const router = inject(Router);
    const accountDialog = inject(AccountDialogService);

    const isAuthenticated = authService.isLoggedIn();

    const storedDni = localStorage.getItem('dni');
    const routeDni = route.params['dni'];

    if (!isAuthenticated) {
        const encodedUrl = encodeURIComponent(state.url);
        localStorage.setItem('redirectUrl', encodedUrl);

        accountDialog.openLogin().then(dialogRef => dialogRef.afterClosed().subscribe(result => {
            if (result) {
                const encodedRedirectUrl = localStorage.getItem('redirectUrl') || '/home';
                const redirectUrl = decodeURIComponent(encodedRedirectUrl);

                router.navigateByUrl(redirectUrl).then(success => {
                    // También es false si el login ya había navegado a esa misma página
                    if (!success && router.url !== redirectUrl) {
                        console.error('Error al navegar a la URL:', redirectUrl);
                        router.navigate(['/home']);
                    }
                });

                localStorage.removeItem('redirectUrl');
            } else {
                router.navigate(['/home']);
            }
        }));

        return false;
    }

    if (routeDni && storedDni && routeDni !== storedDni) {
        router.navigate(['/home']);
        return false;
    }

    return true;


};
