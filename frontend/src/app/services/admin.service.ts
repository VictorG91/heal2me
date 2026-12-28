import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { IDoctor } from '../interfaces/idoctor';

@Injectable({
    providedIn: 'root'
})
export class AdminService {

    private httpClient = inject(HttpClient);
    private baseUrl = `${environment.apiUrl}/admin`;

    // Obtiene los doctores pendientes de aprobar.
    getPendingDoctors(): Promise<IDoctor[]> {
        return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/doctors/pending`));
    }

    // Aprueba el alta de un doctor.
    approveDoctor(id: number): Promise<IDoctor> {
        return lastValueFrom(this.httpClient.put<IDoctor>(`${this.baseUrl}/doctors/${id}/approve`, {}));
    }

    // Rechaza el alta de un doctor y borra su solicitud.
    rejectDoctor(id: number): Promise<void> {
        return lastValueFrom(this.httpClient.delete<void>(`${this.baseUrl}/doctors/${id}`));
    }
}
