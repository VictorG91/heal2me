import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AccountDialogService } from '../../services/account-dialog.service';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-navbar',
    standalone: true,
    imports: [RouterLink, RouterLinkActive],
    templateUrl: './navbar.component.html',
    styleUrl: './navbar.component.css'
})
export class NavbarComponent {

    authService = inject(AuthService);
    private accountDialog = inject(AccountDialogService);

    dni: string | null = null;
    role: string | null = null;
    isAuthenticated = this.authService.isLoggedIn();
    isMenuCollapsed = true;
    
    ngOnInit(){
        this.dni = localStorage.getItem('dni');
        this.role = localStorage.getItem('role');
    }

    openLoginModal() {
        this.accountDialog.openLogin();
    }

    openSignupModal() {
        this.accountDialog.openSignup();
    }

    get dashboardUrl(): string {
        return this.role === 'admin' ? '/admin' : `/${this.role}/dashboard`;
    }

    logout(){
        this.authService.logout();
    }
}
