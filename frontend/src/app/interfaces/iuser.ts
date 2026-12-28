import { IAppointment } from "./iappointment";

export interface IUser {
    id:             number;
    name:           string;
    last_name:      string;
    dni:            string;
    birthday:       Date;
    discharge_date: Date;
    phone:          string;
    email:          string;
    active:         boolean;
    appointments:   IAppointment[];
}
