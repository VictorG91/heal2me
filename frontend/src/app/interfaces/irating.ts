import { IDoctor } from "./idoctor";
import { IUser } from "./iuser";

// La API solo devuelve el nombre del doctor y del usuario, porque el listado de reseñas es público
export interface IRating {
        id:         number;
        rating:     number;
        feedback:   string;
        date:       Date;
        doctor:     Pick<IDoctor, 'id' | 'name' | 'last_name'>;
        user:       Pick<IUser, 'id' | 'name' | 'last_name'>;
}
