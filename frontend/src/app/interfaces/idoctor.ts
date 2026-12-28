import { IAppointment } from "./iappointment";
import { IRating } from "./irating";
import { ISpeciality } from "./ispeciality";

export interface IDoctor {
    id:             number;
    name:           string;
    last_name:      string;
    dni:            string;
    birthday:       Date;
    discharge_date: Date;
    phone:          string;
    email:          string;
    biography:      string;
    medical_reg:    number;
    photo:          string;
    province:       string;
    region:         string;
    active:         boolean;
    specialities:   ISpeciality[];
    appointments:   IAppointment[];
    averageRating?: number;
    countRatings?:  number;
}
