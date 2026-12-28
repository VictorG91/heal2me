import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import Swal from 'sweetalert2';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { FooterComponent } from '../../components/footer/footer.component';
import { IDoctor } from '../../interfaces/idoctor';
import { AdminService } from '../../services/admin.service';
import { DoctorService } from '../../services/doctor.service';

@Component({
    selector: 'app-admin-dashboard',
    standalone: true,
    imports: [NavbarComponent, FooterComponent, DatePipe],
    templateUrl: './admin-dashboard.component.html',
    styleUrl: './admin-dashboard.component.css'
})
export class AdminDashboardComponent implements OnInit {

    private adminService = inject(AdminService);
    private doctorService = inject(DoctorService);
    private alert = inject(MatSnackBar);

    pendingDoctors: IDoctor[] = [];
    doctors: IDoctor[] = [];
    searchText = '';
    isLoading = true;
    loadFailed = false;
    isSaving = false;

    ngOnInit(): void {
        this.loadDoctors();
    }

    async loadDoctors(): Promise<void> {
        this.isLoading = true;
        this.loadFailed = false;
        try {
            [this.pendingDoctors, this.doctors] = await Promise.all([
                this.adminService.getPendingDoctors(),
                this.doctorService.getAll()
            ]);
        } catch (error) {
            console.error('Error al cargar los doctores:', error);
            this.loadFailed = true;
        } finally {
            this.isLoading = false;
        }
    }

    approve(doctor: IDoctor): Promise<void> {
        return this.save(() => this.adminService.approveDoctor(doctor.id),
            `${doctor.name} ${doctor.last_name} ya puede iniciar sesión`);
    }

    async reject(doctor: IDoctor): Promise<void> {
        const result = await Swal.fire({
            icon: 'warning',
            title: `¿Rechazar a ${doctor.name} ${doctor.last_name}?`,
            text: 'Se borrará su solicitud. Podrá volver a registrarse.',
            showCancelButton: true,
            confirmButtonText: 'Rechazar',
            cancelButtonText: 'Volver',
            focusCancel: true
        });
        if (result.isConfirmed) {
            await this.save(() => this.adminService.rejectDoctor(doctor.id), 'Solicitud rechazada');
        }
    }

    async block(doctor: IDoctor): Promise<void> {
        const result = await Swal.fire({
            icon: 'warning',
            title: `¿Bloquear a ${doctor.name} ${doctor.last_name}?`,
            text: 'Se cerrará su sesión y no podrá entrar ni recibir citas nuevas. Las que ya tiene no se cancelan.',
            showCancelButton: true,
            confirmButtonText: 'Bloquear',
            cancelButtonText: 'Volver',
            focusCancel: true
        });
        if (result.isConfirmed) {
            await this.save(() => this.doctorService.disableDoctor(doctor.id), 'Doctor bloqueado');
        }
    }

    unblock(doctor: IDoctor): Promise<void> {
        return this.save(() => this.doctorService.enableDoctor(doctor.id), 'Doctor desbloqueado');
    }

    // Busca por nombre, apellidos, DNI o número de colegiado.
    get filteredDoctors(): IDoctor[] {
        const text = this.searchText.trim().toLowerCase();
        return this.doctors.filter(doctor =>
            `${doctor.name} ${doctor.last_name} ${doctor.dni} ${doctor.medical_reg}`.toLowerCase().includes(text));
    }

    specialitiesOf(doctor: IDoctor): string {
        return doctor.specialities.map(speciality => speciality.name).join(', ');
    }

    private async save(request: () => Promise<unknown>, successMessage: string): Promise<void> {
        this.isSaving = true;
        try {
            await request();
            this.showMessage(successMessage);
        } catch (error) {
            console.error('Error al guardar:', error);
            const reason = error instanceof HttpErrorResponse ? error.error?.detail : null;
            this.showMessage(reason || 'No se ha podido guardar el cambio');
        } finally {
            this.isSaving = false;
        }
        await this.loadDoctors();
    }

    private showMessage(message: string): void {
        this.alert.open(message, 'Cerrar', { duration: 4000, horizontalPosition: 'center', verticalPosition: 'top' });
    }
}
