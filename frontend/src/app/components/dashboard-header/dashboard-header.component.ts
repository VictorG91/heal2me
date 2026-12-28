import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AvatarComponent } from '../avatar/avatar.component';

// Saludo y accesos al perfil, comunes a los paneles de paciente y doctor.
@Component({
    selector: 'app-dashboard-header',
    standalone: true,
    imports: [AvatarComponent],
    template: `
        <app-avatar [photo]="photo" [name]="name + ' ' + lastName"></app-avatar>
        <h1>Hola, {{ name }}</h1>
        <div class="actions">
            <button type="button" class="btn btn-heal-outline" (click)="viewProfile.emit()">
                <i class="bi bi-person" aria-hidden="true"></i> Ver perfil
            </button>
            <button type="button" class="btn btn-heal-outline" (click)="editProfile.emit()">
                <i class="bi bi-pencil" aria-hidden="true"></i> Editar perfil
            </button>
            <button type="button" class="btn btn-heal-outline" (click)="viewRatings.emit()">
                <i class="bi bi-star" aria-hidden="true"></i> Ver reseñas
            </button>
        </div>
    `,
    styles: `
        :host {
            --avatar-size: 64px;
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 1rem;
        }
        h1 {
            flex: 1;
            min-width: 0;
            margin: 0;
            font-size: 1.75rem;
            font-weight: 700;
            color: var(--color-texto);
            overflow-wrap: anywhere;
        }
        .actions {
            display: flex;
            flex-wrap: wrap;
            gap: .5rem;
        }
        @media (max-width: 767px) {
            :host { --avatar-size: 48px; }
            h1 { font-size: 1.4rem; }
            .actions { width: 100%; }
            .actions .btn { flex: 1 1 auto; padding-inline: .5rem; font-size: .9rem; }
        }
    `
})
export class DashboardHeaderComponent {
    @Input({ required: true }) name!: string;
    @Input() lastName = '';
    @Input() photo?: string | null;

    @Output() viewProfile = new EventEmitter<void>();
    @Output() editProfile = new EventEmitter<void>();
    @Output() viewRatings = new EventEmitter<void>();
}
