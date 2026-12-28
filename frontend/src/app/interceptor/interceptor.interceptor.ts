import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const interceptorInterceptor: HttpInterceptorFn = (req, next) => {

    const authService = inject(AuthService);
    const router = inject(Router);

    const token = localStorage.getItem('token');

    if (token && isTokenExpired(token)) {
        authService.logout();
        setTimeout(() => {
            router.navigate(['/home']);
        }, 0);
        return throwError(() => new Error('Token expirado'));
    }

    const newRequest = req.clone({
        headers: req.headers.append('Authorization', `Bearer ${token}`)
    })

    return next(newRequest).pipe(
        catchError((error: HttpErrorResponse) => {
            if (error.status === 401) {
                authService.logout();
                router.navigate(['/home']);
            }
            return throwError(() => error);
        })
    );
};

function isTokenExpired(token: string): boolean {
    try {
        const expiration = (JSON.parse(atob(token.split('.')[1]))).exp;
        return (Math.floor((new Date).getTime() / 1000)) >= expiration;
    } catch (error) {
        return true
    }
}
