import { TestBed } from '@angular/core/testing';
import { MAT_DATE_LOCALE } from '@angular/material/core';
import { SPANISH_DATE_FORMATS, SpanishDateAdapter } from './spanish-date-adapter';

describe('SpanishDateAdapter', () => {
    let adapter: SpanishDateAdapter;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [SpanishDateAdapter, { provide: MAT_DATE_LOCALE, useValue: 'es-ES' }]
        });
        adapter = TestBed.inject(SpanishDateAdapter);
    });

    it('lee el día antes que el mes', () => {
        expect(adapter.parse('4/1/2027')).toEqual(new Date(2027, 0, 4));
    });

    it('rechaza fechas que no existen o que no entiende', () => {
        expect(adapter.isValid(adapter.parse('31/02/2027')!)).toBeFalse();
        expect(adapter.isValid(adapter.parse('12/31/2027')!)).toBeFalse();
        expect(adapter.isValid(adapter.parse('hola')!)).toBeFalse();
    });

    it('deja vacío un campo vacío', () => {
        expect(adapter.parse('  ')).toBeNull();
    });

    it('muestra DD/MM/AAAA y empieza la semana en lunes', () => {
        expect(adapter.format(new Date(2027, 0, 4), SPANISH_DATE_FORMATS.display.dateInput)).toBe('04/01/2027');
        expect(adapter.getFirstDayOfWeek()).toBe(1);
    });
});
