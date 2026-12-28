import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root'
})
export class AuthService {

    private apiURL = `${environment.apiUrl}/auth/login`;

    httpClient = inject(HttpClient);

    constructor() { }

    login(dni: string, password: string, role: string): Observable<any> {
        const body = { dni, password, role };

        const headers = new HttpHeaders().set('Content-Type', 'application/json');
        return this.httpClient.post<any>(this.apiURL, body, { headers }).pipe(
            map((response) => response.token)
        );
    }

    logout() {
        localStorage.removeItem('token');
        localStorage.removeItem('dni');
        localStorage.removeItem('role');
        localStorage.removeItem('redirectUrl');
        window.location.assign('/home');
    }

    isLoggedIn(): boolean {
        return !!localStorage.getItem('token');
    }

}
