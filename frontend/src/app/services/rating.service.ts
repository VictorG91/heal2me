import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { IRating } from '../interfaces/irating';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root'
})
export class RatingService {

    httpClient = inject(HttpClient);
    private baseUrl: string = `${environment.apiUrl}/ratings`;

    constructor() { }

    // Obtener todas las reseñas
    getAllRatings(): Promise<IRating[]> {
        const url = `${this.baseUrl}/all`;
        return lastValueFrom(this.httpClient.get<IRating[]>(url));
    }

    // Obtener numero de reseñas de un doctor por DNI
    getCountByDoctor(dni: string): Promise<number> {
        const url = `${this.baseUrl}/countByDoctor/${encodeURIComponent(dni)}`;
        return lastValueFrom(this.httpClient.get<number>(url));
    }

    // Obtener todas las reseñas de un doctor por DNI
    getAllByDoctor(dni: string): Promise<IRating[]> {
        const url = `${this.baseUrl}/by-doctor/${encodeURIComponent(dni)}`;
        return lastValueFrom(this.httpClient.get<IRating[]>(url));
    }

    // Obtener todas las reseñas de un usuario por DNI
    getAllByUser(dni: string): Promise<IRating[]> {
        const url = `${this.baseUrl}/by-user/${encodeURIComponent(dni)}`;
        return lastValueFrom(this.httpClient.get<IRating[]>(url));
    }

    // Obtener la calificación promedio de un doctor por DNI
    getAverageByDoctor(dni: string): Promise<number> {
        const url = `${this.baseUrl}/avg-doctor/${encodeURIComponent(dni)}`;
        return lastValueFrom(this.httpClient.get<number>(url));
    }

    //Obtener una calificación asociada a un usuario y un doctor
    getRatingByUserAndDoctor(doctorDni: string, userDni: string): Promise<IRating>{
        const url = `${this.baseUrl}/byUserDoctor?doctorDni=${encodeURIComponent(doctorDni)}&userDni=${encodeURIComponent(userDni)}`;
        return lastValueFrom(this.httpClient.get<IRating>(url));
    }

    // Actualizar una reseña por ID
    updateRating(id: number, rating: IRating): Promise<IRating> {
        const url = `${this.baseUrl}/updateRating/${id}`;
        return lastValueFrom(this.httpClient.put<IRating>(url, rating));
    }

    // Eliminar una reseña por ID
    deleteRating(id: number): Promise<string> {
        const url = `${this.baseUrl}/deleteRating/${id}`;
        return lastValueFrom(this.httpClient.delete<string>(url));
    }

    // Crear una nueva reseña
    addRating(dniUser: string, dniDoctor: string, rating: IRating): Promise<IRating> {
        const url = `${this.baseUrl}/addRating?dniUser=${encodeURIComponent(dniUser)}&dniDoctor=${encodeURIComponent(dniDoctor)}`;
        return lastValueFrom(this.httpClient.post<IRating>(url, rating));
    }
}
