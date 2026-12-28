import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { IAppointment } from '../interfaces/iappointment';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AppointmentService {

  httpClient = inject(HttpClient);
  private baseUrl: string = `${environment.apiUrl}/appointments`;

  constructor() { }

  // Obtiene las citas del doctor por su DNI.
  getAllByDoctor(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-doctor/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene las citas del usuario por su DNI.
  getAllByUser(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-user/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene las citas por el estado.
  getAllByStatus(status: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-status/${encodeURIComponent(status)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene las citas por el estado y DNI de usuario.
  getAllByStatusAndUser(status: string, dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-user/status/${encodeURIComponent(status)}/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

   // Obtiene citas futuras de un doctor por su DNI.
   getAllByDoctorAndFutureAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-doctor/future-date/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas pasadas de un doctor por su DNI.
  getAllByDoctorAndPastAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-doctor/past-date/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas futuras de un usuario por su DNI.
  getAllByUserAndFutureAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-user/future-date/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas pasadas de un usuario por su DNI.
  getAllByUserAndPastAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-user/past-date/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas futuras de un doctor y un usuario por sus DNIs.
  getAllByDoctorAndUserAndFutureAppointments(dniDoctor: string, dniUser: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-doctor-user/future-date/${encodeURIComponent(dniDoctor)}/${encodeURIComponent(dniUser)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas pasadas de un doctor y un usuario por sus DNIs.
  getAllByDoctorAndUserAndPastAppointments(dniDoctor: string, dniUser: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/by-doctor-user/past-date/${encodeURIComponent(dniDoctor)}/${encodeURIComponent(dniUser)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Crea una nueva cita.
  createAppointment(userDni: string, doctorDni: string, specialityId: number, appointment: IAppointment): Promise<IAppointment> {
    const url = `${this.baseUrl}/profile/addAppointment`;
    const params = new URLSearchParams({
      userDni: encodeURIComponent(userDni),
      doctorDni: encodeURIComponent(doctorDni),
      specialityId: specialityId.toString()
    });

    return lastValueFrom(this.httpClient.post<IAppointment>(`${url}?${params.toString()}`, appointment));
  }

  // Actualiza una cita existente por ID.
  updateAppointment(id: number, appointment: IAppointment): Promise<IAppointment> {
    const url = `${this.baseUrl}/profile/updateAppointment/${id}`;
    return lastValueFrom(this.httpClient.put<IAppointment>(url, appointment));
  }

  // Cancela una cita. No se borra: queda marcada como cancelada.
  cancelAppointment(id: number): Promise<IAppointment> {
    const url = `${this.baseUrl}/profile/cancelAppointment/${id}`;
    return lastValueFrom(this.httpClient.put<IAppointment>(url, {}));
  }

  // Obtiene las horas ocupadas de un doctor en un día (AAAA-MM-DD), con formato HH:mm.
  async getBusyHours(doctorId: number, date: string): Promise<string[]> {
    const url = `${this.baseUrl}/busy-hours/${doctorId}`;
    const hours = await lastValueFrom(this.httpClient.get<string[]>(url, { params: { date } }));
    return hours.map(hour => hour.slice(0, 5));
  }

  // Obtiene citas futuras de un doctor por su DNI.
  getAllByDoctorAndTodayAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/today/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene citas futuras de un doctor por su DNI.
  getAllByDoctorAndPostAppointments(dni: string): Promise<IAppointment[]> {
    const url = `${this.baseUrl}/future/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IAppointment[]>(url));
  }

  // Obtiene cantidad de citas.
  getCountAppointments() : Promise<number> {
      return lastValueFrom(this.httpClient.get<number>(`${this.baseUrl}/count`));
  }
}
