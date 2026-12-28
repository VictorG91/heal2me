import { Injectable } from '@angular/core';
import { MatDateFormats, NativeDateAdapter } from '@angular/material/core';

// El adaptador nativo interpreta lo que se escribe como MM/DD/AAAA. Este lo lee como DD/MM/AAAA.
@Injectable()
export class SpanishDateAdapter extends NativeDateAdapter {

    override parse(value: unknown): Date | null {
        if (typeof value !== 'string') {
            return super.parse(value);
        }
        if (!value.trim()) {
            return null;
        }

        const match = /^(\d{1,2})[\/.-](\d{1,2})[\/.-](\d{4})$/.exec(value.trim());
        if (!match) {
            return this.invalid();
        }

        const [day, month, year] = match.slice(1).map(Number);
        const date = new Date(year, month - 1, day);
        // Date convierte el 31/02 en un día de marzo: aquí se rechaza
        return date.getMonth() === month - 1 && date.getDate() === day ? date : this.invalid();
    }

    override getFirstDayOfWeek(): number {
        return 1;
    }
}

export const SPANISH_DATE_FORMATS: MatDateFormats = {
    parse: { dateInput: null },
    display: {
        dateInput: { day: '2-digit', month: '2-digit', year: 'numeric' },
        monthYearLabel: { month: 'short', year: 'numeric' },
        dateA11yLabel: { day: 'numeric', month: 'long', year: 'numeric' },
        monthYearA11yLabel: { month: 'long', year: 'numeric' }
    }
};
