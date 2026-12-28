import { TestBed } from '@angular/core/testing';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { SignupFormComponent } from './signup-form.component';
import { CcaaregionService } from '../../services/ccaaregion.service';
import { DoctorService } from '../../services/doctor.service';
import { SpecialityService } from '../../services/speciality.service';
import { UserService } from '../../services/user.service';

describe('SignupFormComponent', () => {
    const patient = {
        name: 'Luis', last_name: 'Pérez', dni: '12345678Z', birthday: '1990-05-01',
        phone: '600123456', email: 'luis@correo.com', password: 'una-clave-larga'
    };
    let users: jasmine.SpyObj<UserService>;
    let component: SignupFormComponent;

    beforeEach(() => {
        users = jasmine.createSpyObj('UserService', ['createUser']);
        const regions = jasmine.createSpyObj('CcaaregionService', ['getAllRegions', 'getProvincesByRegion']);
        regions.getProvincesByRegion.and.resolveTo([]);

        TestBed.configureTestingModule({
            imports: [SignupFormComponent],
            providers: [
                { provide: UserService, useValue: users },
                { provide: DoctorService, useValue: {} },
                { provide: SpecialityService, useValue: {} },
                { provide: CcaaregionService, useValue: regions },
                { provide: MatDialogRef, useValue: {} },
                { provide: MatDialog, useValue: {} }
            ]
        });
        component = TestBed.createComponent(SignupFormComponent).componentInstance;
    });

    it('un paciente no necesita los datos de doctor, y no se envían', () => {
        component.signUpForm.patchValue(patient);

        expect(component.signUpForm.valid).toBeTrue();
        expect(component.signUpForm.value).toEqual(patient);
    });

    it('un doctor no puede registrarse sin sus datos profesionales', () => {
        component.signUpForm.patchValue(patient);
        component.setDoctorSignUp(true);

        const { region, province, specialities } = component.signUpForm.controls;
        expect([region.invalid, province.invalid, specialities.invalid]).toEqual([true, true, true]);
    });

    it('rechaza el nombre vacío y las fechas futuras', () => {
        component.signUpForm.patchValue({ ...patient, name: '   ', birthday: '2999-01-01' });

        expect(component.signUpForm.controls.name.invalid).toBeTrue();
        expect(component.signUpForm.controls.birthday.hasError('future')).toBeTrue();
    });

    it('al cambiar de comunidad borra la provincia', () => {
        component.setDoctorSignUp(true);
        component.signUpForm.patchValue({ province: 'Madrid' });
        component.signUpForm.controls.region.setValue('Andalucía');

        expect(component.signUpForm.controls.province.value).toBe('');
    });

    it('señala el DNI cuando ya está registrado', async () => {
        users.createUser.and.rejectWith({ status: 409, error: { detail: 'El DNI ya está registrado' } });
        component.signUpForm.patchValue(patient);

        await component.submit();

        expect(component.errorOf('dni')).toBe('Este DNI ya está registrado');
    });
});
