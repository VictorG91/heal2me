import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { IProvince } from '../interfaces/iprovince';
import { lastValueFrom } from 'rxjs';
import { IRegion } from '../interfaces/iregion';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CcaaregionService {

    httpClient = inject(HttpClient);
    private baseUrl: string = environment.apiUrl
    
    constructor() { }

    getAllRegions(): Promise<IRegion[]> {
        return lastValueFrom(this.httpClient.get<IRegion[]>(`${this.baseUrl}/regions/all`));
    }

    getProvincesByRegion(regionId: number): Promise<IProvince[]> {
        return lastValueFrom(this.httpClient.get<IProvince[]>(`${this.baseUrl}/provinces/byRegion?regionId=${regionId}`));
    }

}
