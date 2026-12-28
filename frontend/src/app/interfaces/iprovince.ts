import { IRegion } from "./iregion";

export interface IProvince {
    id: number;
    nombre: string;
    comunidad_autonoma: IRegion;
}
