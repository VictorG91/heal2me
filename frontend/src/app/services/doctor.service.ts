import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { IDoctor } from '../interfaces/idoctor';
import { lastValueFrom } from 'rxjs';
import { IUser } from '../interfaces/iuser';
import { IDoctorSignUp } from '../interfaces/idoctor-sign-up';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class DoctorService {

  httpClient = inject(HttpClient);
  private baseUrl: string = `${environment.apiUrl}/doctors`
    
  constructor() { }

  // Obtiene todos los doctores.
  getAll() : Promise<IDoctor[]>{
    return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/all`));
  }

  // Obtiene solo los doctores en activo.
  getAllEnable() : Promise<IDoctor[]>{
    return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/allEnable`));
  }  

  // Obtiene doctores por la Comunidad Autonoma especificada.
  getByRegion(region: string): Promise<IDoctor[]> {
    const url = `${this.baseUrl}/region?region=${encodeURIComponent(region)}`;
    return lastValueFrom(this.httpClient.get<IDoctor[]>(url));
  }
  
  // Obtiene doctores por la provincia especificada.
  getByProvince(province: string): Promise<IDoctor[]> {
    const url = `${this.baseUrl}/province?province=${encodeURIComponent(province)}`;
    return lastValueFrom(this.httpClient.get<IDoctor[]>(url));
  }

  // Obtiene un solo doctor filtrado por su DNI.
  getByDni(dni: string): Promise<IDoctor> {
    const url = `${this.baseUrl}/dni/${encodeURIComponent(dni)}`;
    return lastValueFrom(this.httpClient.get<IDoctor>(url));
  }
  
  // Obtiene un solo doctor filtrado por su ID.
  getById(id: number): Promise<IDoctor> {
    const url = `${this.baseUrl}/id/${id}`;
    return lastValueFrom(this.httpClient.get<IDoctor>(url));
  }
  
  // Deshabilita al doctor con el ID proporcionado.
  disableDoctor(id: number): Promise<IDoctor> {
    const url = `${this.baseUrl}/disabled/${id}`;
    return lastValueFrom(this.httpClient.put<IDoctor>(url, {}));  
  }
  
  // Habilita al doctor con el ID proporcionado.
  enableDoctor(id: number): Promise<IDoctor> {
    const url = `${this.baseUrl}/enabled/${id}`;
    return lastValueFrom(this.httpClient.put<IDoctor>(url, {})); 
  }
  
  // Crea un doctor con los parametros introducidos.
  createDoctor(doctor: IDoctorSignUp): Promise<IDoctorSignUp> {
    const url = `${this.baseUrl}/profile/addDoctor`;
    return lastValueFrom(this.httpClient.post<IDoctorSignUp>(url, doctor));
  }
  
  // Actualiza los detalles de un doctor existente.
  updateDoctor(id: number, doctor: IDoctor): Promise<IDoctor> {
    const url = `${this.baseUrl}/profile/updateDoctor/${id}`;
    return lastValueFrom(this.httpClient.put<IDoctor>(url, doctor));
  }
  
  // Obtiene doctores filtrados por especialidad y región.
  getBySpecialityAndRegion(speciality: string, region: string): Promise<IDoctor[]> {
    const url = `${this.baseUrl}/search-spec-reg?speciality=${encodeURIComponent(speciality)}&region=${encodeURIComponent(region)}`;
    return lastValueFrom(this.httpClient.get<IDoctor[]>(url));
  }
  
  // Obtiene doctores filtrados por especialidad.
  getBySpeciality(speciality: string): Promise<IDoctor[]> {
    const url = `${this.baseUrl}/search-speciality?speciality=${encodeURIComponent(speciality)}`;
    return lastValueFrom(this.httpClient.get<IDoctor[]>(url));
  }
  
  // Realiza una búsqueda de doctores según un término proporcionado.
  searchDoctors(data: string): Promise<IDoctor[]> {
    const url = `${this.baseUrl}/search?data=${encodeURIComponent(data)}`;
    return lastValueFrom(this.httpClient.get<IDoctor[]>(url));
  }
  
  // Obtiene pacientes por id del doctor.
  getPatientsByDoctorId(id: number): Promise<IUser[]> {
    const url = `${this.baseUrl}/patientsList/${id}`;
    return lastValueFrom(this.httpClient.get<IUser[]>(url));
  }

  // Realiza una búsqueda de pacientes asociados a un doctor según un término proporcionado.
  searchPatientsByDoctorId(id: number, data: string): Promise<IUser[]> {
    const url = `${this.baseUrl}/patientsSearch/${id}?data=${encodeURIComponent(data)}`;
    return lastValueFrom(this.httpClient.get<IUser[]>(url));
  }
  
  // Realiza una búsqueda de doctores según un término proporcionado.
  searchDoctorsByLocation(data: string): Promise<IDoctor[]> {
    return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/searchByLocation`, { params : {data}}));
  }

  // Obtiene cantidad de doctores.
  getCountDoctors() : Promise<number> {
    return lastValueFrom(this.httpClient.get<number>(`${this.baseUrl}/count`));
  }

}
