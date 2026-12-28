import { IDoctor } from "./idoctor";
import { ISpeciality } from "./ispeciality";
import { IUser } from "./iuser";

export interface IAppointment {
    id:                 number;
    doctor:             IDoctor;
    user:               IUser;
    speciality:         ISpeciality;
    appointments_date:   Date;
    status:             string;
    notes:              string;
    report:             string;
    creation_date:      Date;
}
