import { Component, inject, Input, viewChild } from '@angular/core';
import { AppointmentService } from '../../services/appointment.service';
import { IAppointment } from '../../interfaces/iappointment';
import { IDoctor } from '../../interfaces/idoctor';
import { CommonModule } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { AppointmentDetailsDialogComponent } from '../modals/appointment-details-dialog/appointment-details-dialog.component';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { PatientDetailsDialogComponent } from '../modals/patient-details-dialog/patient-details-dialog.component';
import { IUser } from '../../interfaces/iuser';
import { EditMedicalReportComponent } from '../modals/edit-medical-report/edit-medical-report.component';

@Component({
  selector: 'app-today-dates-doctor',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatDialogModule, MatDialogModule, MatMenuModule],
  templateUrl: './today-dates-doctor.component.html',
  styleUrl: './today-dates-doctor.component.css'
})
export class TodayDatesDoctorComponent {

    readonly menuTrigger = viewChild.required(MatMenuTrigger);

    appointmentService = inject(AppointmentService);
    arrAppointments : IAppointment [] = [];
    isLoaded = false;
    dialog = inject(MatDialog);
  
    @Input() doctor!: IDoctor;
  
    constructor(){
      this.arrAppointments = [];
    }
    
    async ngOnInit(): Promise<void> {
      try {
          this.arrAppointments = await this.appointmentService.getAllByDoctorAndTodayAppointments(this.doctor.dni);
  
          this.arrAppointments.sort((a, b) => new Date(a.appointments_date).getTime() - new Date(b.appointments_date).getTime());

      } catch (err) {
          console.error('Error al conectar a la API:', err);
      } finally {
        this.isLoaded = true;
      }
    }

    openAppointmentDetails(appointment: IAppointment): void {
      const dialogRef = this.dialog.open(AppointmentDetailsDialogComponent, {
        width: '400px',
        data: appointment
      });
    
          dialogRef.afterClosed().subscribe(result => {
            if (result && result.action === 'cancel' || 'update') {
              this.ngOnInit();
            }
          });
        }

  openPatientDetails(user: IUser): void {

    const dialogRef = this.dialog.open(PatientDetailsDialogComponent, {
      width: '80em',
      height: '25em',
      data: user
    });

    dialogRef.afterClosed().subscribe(() => {
      this.menuTrigger().focus();
    });
  }

      openEditDialog(appointment: IAppointment): void {
      const dialogRef = this.dialog.open(EditMedicalReportComponent, {
        width: '600px',
        height: '500px',
        maxWidth: '90vw',
        maxHeight: '90vh',
        panelClass: 'custom-dialog-container',
        data: appointment
      });
  
      dialogRef.afterClosed().subscribe(updatedReport => {
        if (updatedReport !== undefined) {
          appointment.report = updatedReport;
        }
      });
    }
}
