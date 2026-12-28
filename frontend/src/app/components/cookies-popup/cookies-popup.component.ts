import { Component } from '@angular/core';

@Component({
    selector: 'app-cookies-popup',
    standalone: true,
    imports: [],
    templateUrl: './cookies-popup.component.html',
    styleUrl: './cookies-popup.component.css'
})
export class CookiesPopupComponent {

    isCookieAccepted: boolean = false;
    showBanner: boolean = true;

    ngOnInit(): void {
        this.isCookieAccepted = localStorage.getItem('cookieAccepted') === 'true';
    }

    toggleBanner(): void {
        this.showBanner = !this.showBanner;
    }

    acceptCookies(): void {
        localStorage.setItem('cookieAccepted', 'true');
        this.isCookieAccepted = true;
        this.showBanner = false;
    }

}
