import { Component, Input } from '@angular/core';

// Foto de una persona. Si no hay foto o no carga, muestra las iniciales.
// Redonda por defecto; cada sitio la ajusta con --avatar-size, --avatar-width, --avatar-height y --avatar-radius.
@Component({
    selector: 'app-avatar',
    standalone: true,
    template: `
        @if (photo && photo !== failedPhoto) {
            <img [src]="photo" [alt]="'Foto de ' + name" (error)="failedPhoto = photo">
        } @else {
            <span aria-hidden="true">{{ initials }}</span>
        }
    `,
    styles: `
        :host {
            display: inline-flex;
            flex: none;
            align-items: center;
            justify-content: center;
            width: var(--avatar-width, var(--avatar-size, 45px));
            height: var(--avatar-height, var(--avatar-size, 45px));
            overflow: hidden;
            border-radius: var(--avatar-radius, 50%);
            background-color: #57e39940;
            color: var(--color-texto);
            font-size: calc(var(--avatar-size, 45px) * .38);
            font-weight: 600;
        }
        img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            object-position: top;
        }
    `
})
export class AvatarComponent {
    @Input() photo?: string | null;
    @Input({ required: true }) name!: string;

    failedPhoto?: string | null;

    get initials(): string {
        return this.name.trim().split(/\s+/).slice(0, 2).map(word => word[0]).join('').toUpperCase();
    }
}
