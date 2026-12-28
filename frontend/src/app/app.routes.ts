import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';
import { authGuard } from './guards/auth.guard';
import { adminGuard } from './guards/admin.guard';

export const routes: Routes = [
    {path:"", pathMatch: "full", redirectTo: "home"},
    {path: "home", component: HomeComponent},
    {path: "user/dashboard", loadComponent: () => import('./pages/user-dashboard/user-dashboard.component').then(m => m.UserDashboardComponent), canActivate: [authGuard]},
    {path: "doctor/dashboard", loadComponent: () => import('./pages/doctor-dashboard/doctor-dashboard.component').then(m => m.DoctorDashboardComponent), canActivate: [authGuard]},
    {
        path: "admin",
        loadComponent: () => import('./pages/admin-dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent),
        canActivate: [adminGuard]
    },
    {path: "specialities/:speciality", loadComponent: () => import('./pages/doctorview-per-speciality/doctorview-per-speciality.component').then(m => m.DoctorviewPerSpecialityComponent), canActivate: [authGuard]},
    {path: "doctor/details/:idDoctor", loadComponent: () => import('./pages/view-doctor/view-doctor.component').then(m => m.ViewDoctorComponent)},
    {path: "faq", loadComponent: () => import('./pages/faq/faq.component').then(m => m.FaqComponent)},
    {path: "cookies", loadComponent: () => import('./pages/cookies-page/cookies-page.component').then(m => m.CookiesPageComponent)},
    {path: "about_us", loadComponent: () => import('./pages/about-us/about-us.component').then(m => m.AboutUsComponent)},
    {path: "contact", loadComponent: () => import('./pages/contact/contact.component').then(m => m.ContactComponent)},
    {path: "error_404", loadComponent: () => import('./pages/error404/error404.component').then(m => m.Error404Component)},
    {path: "**", redirectTo: "error_404"},
];
