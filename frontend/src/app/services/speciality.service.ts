import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ISpeciality } from '../interfaces/ispeciality';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class SpecialityService {

  httpClient = inject(HttpClient);
  private baseUrl: string = `${environment.apiUrl}/specialities`
  
  constructor() { }

  getAll() : Promise<ISpeciality[]> {
    return lastValueFrom(this.httpClient.get<ISpeciality[]>(`${this.baseUrl}/all`));
  }

  getByName(name: string): Promise<ISpeciality> {
    return lastValueFrom(this.httpClient.get<ISpeciality>(`${this.baseUrl}/${name}`));
  }
}
