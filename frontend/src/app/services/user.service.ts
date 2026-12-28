import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { IUser } from '../interfaces/iuser';
import { last, lastValueFrom } from 'rxjs';
import { IDoctor } from '../interfaces/idoctor';
import { IUserSignUp } from '../interfaces/iuser-sign-up';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  httpClient = inject(HttpClient);
  private baseUrl : string = `${environment.apiUrl}/users`

  constructor() { }

  getAll() : Promise<IUser[]> {
    return lastValueFrom(this.httpClient.get<IUser[]>(`${this.baseUrl}/all`))
  }

  getAllActive() : Promise<IUser[]> {
    return lastValueFrom(this.httpClient.get<IUser[]>(`${this.baseUrl}/allActive`))
  }

  getUserById(id : number) : Promise<IUser> {
    return lastValueFrom(this.httpClient.get<IUser>(`${this.baseUrl}/id/${id}`))
  }

  getUserByDni(dni : string) : Promise<IUser> {
    return lastValueFrom(this.httpClient.get<IUser>(`${this.baseUrl}/dni/${encodeURIComponent(dni)}`))
  }

  createUser(user : IUserSignUp) : Promise<IUserSignUp> {
    return lastValueFrom(this.httpClient.post<IUserSignUp>(`${this.baseUrl}/profile/addUser`, user));
  }

  updateUser(id : number, user : IUser) : Promise<IUser> {
    return lastValueFrom(this.httpClient.put<IUser>(`${this.baseUrl}/profile/updateUser/${id}`, user));
  }

  disabledUser(id : number) : Promise<IUser> {
    return lastValueFrom(this.httpClient.put<IUser>(`${this.baseUrl}/disabled/${id}`, {}));
  }

  enabledUser(id : number) : Promise<IUser> {
    return lastValueFrom(this.httpClient.put<IUser>(`${this.baseUrl}/enabled/${id}`, {}));
  }

  getUsersBySearch(data : string) : Promise<IUser[]> {
    return lastValueFrom(this.httpClient.get<IUser[]>(`${this.baseUrl}/search`, { params : {data}}));
  }

  getDoctorsByPatient(id : number) : Promise<IDoctor[]> {
    return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/doctorsList/${id}`));
  }

  getDoctorsBySearch(id : number, data : string) : Promise<IDoctor[]> {
    return lastValueFrom(this.httpClient.get<IDoctor[]>(`${this.baseUrl}/doctorsSearch/${id}`, { params : {data}}));
  }

  // Obtiene cantidad de usuarios.
  getCountUsers() : Promise<number> {
    return lastValueFrom(this.httpClient.get<number>(`${this.baseUrl}/count`));
}
}
