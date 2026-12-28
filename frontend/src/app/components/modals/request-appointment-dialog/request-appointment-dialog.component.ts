import { Component, inject, Inject } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HORAS_DISPONIBLES } from '../../../db/hours.db';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatSelectModule } from '@angular/material/select';
import { IAppointment } from '../../../interfaces/iappointment';
import { IDoctor } from '../../../interfaces/idoctor';
import { IUser } from '../../../interfaces/iuser';
import { UserService } from '../../../services/user.service';
import { AppointmentService } from '../../../services/appointment.service';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router } from '@angular/router';


@Component({
  selector: 'app-request-appointment-dialog',
  standalone: true,
  imports: [
    CommonModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatDatepickerModule,
    MatDialogModule,
    ReactiveFormsModule,
    MatSelectModule,
    MatIconModule,
    MatCardModule,
    MatDividerModule,
  ],
  templateUrl: './request-appointment-dialog.component.html',
  styleUrl: './request-appointment-dialog.component.css',
})
export class RequestAppointmentDialogComponent {
  userService = inject(UserService);
  appointmentForm: FormGroup;
  availableHours = HORAS_DISPONIBLES;
  appointmentService = inject(AppointmentService);
  minDate = new Date();
  user!: IUser;
  type: string = "Solicitar";
  isEditing = false;

  activatedRoute = inject(ActivatedRoute);
  router = inject(Router);

  constructor(
    
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<RequestAppointmentDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { doctor: IDoctor, user: IUser, appointment?: IAppointment, speciality?: string }
  ) {
    this.isEditing = !!this.data.appointment;
    this.type = this.isEditing ? "Cambiar" : "Solicitar";

    // Se propone la especialidad desde la que se ha llegado, o la única que tiene el doctor
    const specialities = this.data.doctor.specialities;
    const speciality = this.data.appointment?.speciality
      ?? specialities.find(({ name }) => name === this.data.speciality)
      ?? (specialities.length === 1 ? specialities[0] : null);

    this.appointmentForm = new FormGroup({
      speciality: new FormControl(speciality, [Validators.required]),
      date: new FormControl(this.isEditing ? new Date(this.data.appointment!.appointments_date) : '', [Validators.required]),
      time: new FormControl(this.isEditing ? this.formatTime(this.data.appointment!.appointments_date) : '', [Validators.required]),
      notes: new FormControl(this.isEditing ? this.data.appointment!.notes : '', [Validators.required])
    });

    this.minDate.setDate(this.minDate.getDate() + 1);

    this.appointmentForm.get('date')!.valueChanges.subscribe(() => this.updateAvailableHours());
    this.updateAvailableHours();
  }

  async ngOnInit() {
    // Si el diálogo lo abre un doctor, el paciente ya viene en data.user
    if (!this.data.user) {
      this.user = await this.userService.getUserByDni(
        localStorage.getItem('dni') || ''
      );
    }
  }

  // Quita las horas ocupadas del día elegido. Si la consulta falla se muestran todas: el servidor las comprueba igual.
  async updateAvailableHours(): Promise<void> {
    const date = this.selectedDate();
    if (!date) {
      this.availableHours = HORAS_DISPONIBLES;
      return;
    }

    let busyHours: string[] = [];
    try {
      busyHours = await this.appointmentService.getBusyHours(this.data.doctor.id, date);
    } catch (error) {
      console.error('Error al consultar las horas ocupadas:', error);
    }
    if (date !== this.selectedDate()) {
      return; // Se ha elegido otro día mientras tanto
    }

    // Al cambiar una cita, su propia hora sigue disponible
    const current = this.data.appointment && new Date(this.data.appointment.appointments_date);
    const ownHour = current && this.formatDate(current) === date ? this.formatTime(current) : null;
    this.availableHours = HORAS_DISPONIBLES.filter(({ valor }) => valor === ownHour || !busyHours.includes(valor));

    const time = this.appointmentForm.get('time')!;
    if (time.value && !this.availableHours.some(({ valor }) => valor === time.value)) {
      time.setValue('');
    }
  }

  // Día elegido en el formulario (AAAA-MM-DD), o null si no hay ninguno válido.
  private selectedDate(): string | null {
    const date = this.appointmentForm.get('date')!.value;
    return date instanceof Date && !isNaN(date.getTime()) ? this.formatDate(date) : null;
  }

  private formatDate(date: Date): string {
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    return `${date.getFullYear()}-${month}-${date.getDate().toString().padStart(2, '0')}`;
  }

  formatTime(date: string | Date): string {
    const dat = new Date(date);
    return `${dat.getHours().toString().padStart(2, '0')}:${dat.getMinutes().toString().padStart(2, '0')}`;
  }

  onSubmit(): void {
    if (this.appointmentForm.valid) {
      const formValues = this.appointmentForm.value;

      const appointmentDate = new Date(formValues.date);
      const hourParts = formValues.time.split(':');
      appointmentDate.setHours(parseInt(hourParts[0]), parseInt(hourParts[1]), 0, 0); 

      const adjustedAppointmentDate = new Date(appointmentDate.getTime() - appointmentDate.getTimezoneOffset() * 60000);

      const updatedAppointment: Partial<IAppointment> = {
        ...this.data.appointment,
        appointments_date: adjustedAppointmentDate,
        notes: formValues.notes
      };

      if (this.isEditing) {
        this.dialogRef.close({ action: 'update', appointment: updatedAppointment });
      } else {
        updatedAppointment.doctor = this.data.doctor;
        updatedAppointment.user = this.data.user || this.user;
        updatedAppointment.speciality = formValues.speciality;
        updatedAppointment.report = '';
        updatedAppointment.creation_date = new Date();

        this.dialogRef.close({ action: 'created', appointment: updatedAppointment });
      }
    }
  }

  selectTime(time: string): void {
    this.appointmentForm.get('time')?.setValue(time);
  }

  onCancel():void{
    this.dialogRef.close();
  }
}
