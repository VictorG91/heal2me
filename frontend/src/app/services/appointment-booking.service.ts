import { HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import emailjs from 'emailjs-com';
import Swal from 'sweetalert2';
import { IAppointment } from '../interfaces/iappointment';
import { AppointmentService } from './appointment.service';

// Guarda la cita y, solo si el servidor la acepta, avisa al usuario y envía el correo.
@Injectable({
  providedIn: 'root'
})
export class AppointmentBookingService {

  private appointmentService = inject(AppointmentService);
  private alert = inject(MatSnackBar);

  constructor() {
    emailjs.init('gHrFhDPv5zArAGFsO');
  }

  // Devuelve true si la cita se ha creado.
  create(appointment: IAppointment): Promise<boolean> {
    return this.save('Su cita se ha creado con éxito', () => this.appointmentService.createAppointment(
      appointment.user.dni, appointment.doctor.dni, appointment.speciality.id, appointment));
  }

  // Devuelve true si la cita se ha cambiado.
  update(appointment: IAppointment): Promise<boolean> {
    return this.save('Su cita se ha cambiado con éxito',
      () => this.appointmentService.updateAppointment(appointment.id, appointment));
  }

  // Devuelve true si la cita se ha cancelado.
  async cancel(id: number): Promise<boolean> {
    try {
      await this.appointmentService.cancelAppointment(id);
    } catch (error) {
      console.error('Error al cancelar la cita:', error);
      this.showError(error, 'No se ha podido cancelar la cita');
      return false;
    }
    this.alert.open('Cita cancelada con éxito', 'Cerrar', {
      duration: 3000,
      panelClass: ['app-notification-success'],
      horizontalPosition: 'center',
      verticalPosition: 'top'
    });
    return true;
  }

  private async save(successMessage: string, request: () => Promise<IAppointment>): Promise<boolean> {
    try {
      const saved = await request();
      this.sendEmail(saved);
    } catch (error) {
      console.error('Error al guardar la cita:', error);
      this.showError(error, 'No se ha podido guardar la cita');
      return false;
    }
    await Swal.fire({ title: successMessage, icon: 'success', draggable: true });
    return true;
  }

  private showError(error: unknown, defaultMessage: string): void {
    // En un 409 el servidor explica el motivo: hora ocupada, fecha pasada o doctor no disponible
    const reason = error instanceof HttpErrorResponse && error.status === 409 ? error.error?.detail : null;
    this.alert.open(reason || defaultMessage, 'Cerrar', {
      duration: 5000,
      panelClass: ['app-notification-error'],
      horizontalPosition: 'center',
      verticalPosition: 'top'
    });
  }

  private sendEmail(appointment: IAppointment): void {
    const date = new Date(appointment.appointments_date);
    const formattedDate = date.toLocaleDateString('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' });
    const formattedTime = date.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' });

    emailjs.send('service_7u3rlh7', 'template_titi0oi', {
      from_name: 'Heal2Me',
      patient_name: appointment.user.name,
      patient_last_name: appointment.user.last_name,
      patient_email: appointment.user.email,
      doctor_name: appointment.doctor.name,
      doctor_last_name: appointment.doctor.last_name,
      doctor_email: appointment.doctor.email,
      notes: appointment.notes,
      speciality: appointment.speciality.name,
      appointment_date: `${formattedDate} a las ${formattedTime}`
    }).catch(error => console.error('Error al enviar el correo:', error));
  }
}
