import { Component, inject, OnInit, PLATFORM_ID } from "@angular/core";
import { AuthService } from "../services/auth.service";
import { RouterLink, Router } from "@angular/router";
import { FetchService } from "../services/fetch.service";
import { NotificationService } from "../services/notification.service";
import { isPlatformBrowser } from "@angular/common";
import { AdminAuthService } from "../services/adminAuth.service";

@Component({
    selector: 'app-header',
    template: `
        <header class="header">
            <div class="header-logo">
                <img src="./assets/eHacksLogo.png" alt="eHacks Logo">
                <h1 [routerLink]="['']" class="header-title">eHacks 2026</h1>
            </div>
            <button class="header-burger" type="button" (click)="toggleMenu()" aria-label="Toggle navigation">
                <span></span><span></span><span></span>
            </button>
            <nav class="header-nav" [class.open]="menuOpen">
                @if(getCurrentPage() !== '/dashboard' && getCurrentPage() !== '/admin') {
                    <a class="header-nav-link" (click)="navigateToFragment('details')">Details</a>
                    <a class="header-nav-link" (click)="navigateToFragment('about')">About</a>
                    <a class="header-nav-link" (click)="navigateToFragment('schedule')">Schedule</a>
                    <a class="header-nav-link" (click)="navigateToFragment('sponsors')">Sponsors</a>
                    <a class="header-nav-link" (click)="navigateToFragment('faq')">FAQ</a>
                    <a [routerLink]="['/teams']" class="header-nav-link" (click)="closeMenu()">Teams</a>
                } 
                @else {
                    <a [routerLink]="['/']" class="header-nav-link" (click)="closeMenu()">Home</a>
                }
                <div class="header-user">
                    @if (auth.isLoggedIn()) {
                        @if(getCurrentPage() === '/dashboard') {
                        <button class="header-user-button" (click)="logout()">Logout</button>
                        }
                         @if(getCurrentPage() === '/admin') {
                        <button class="header-user-button" (click)="adminLogout()">Logout</button>
                        } 
                        @if(getCurrentPage() !== '/dashboard' && getCurrentPage() !== '/admin') {
                            @if(adminAuth.isLoggedIn()){
                                <button [routerLink]="['/admin/dashboard']" class="header-user-button" (click)="closeMenu()">Admin Dashboard</button>
                            } @else {
                                <button [routerLink]="['/dashboard']" class="header-user-button" (click)="closeMenu()">Dashboard</button>
                            }
                        }
                    }
                    @else {
                        <a [routerLink]="['/register']" class="header-user-button" (click)="closeMenu()">Register</a>
                        <a [routerLink]="['/login']" class="header-user-button" (click)="closeMenu()">Login</a>
                    }
                </div>
            </nav>
        </header>
    `,
    styleUrls: ['../../CSS/header.component.css', '../../CSS/base.css'],
    imports: [RouterLink]
})
export class HeaderComponent implements OnInit {
    protected readonly auth = inject(AuthService);
    protected readonly adminAuth = inject(AdminAuthService);
    protected readonly fetchService = inject(FetchService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly router = inject(Router);
    public menuOpen = false;

    public toggleMenu(): void {
        this.menuOpen = !this.menuOpen;
    }

    public closeMenu(): void {
        this.menuOpen = false;
    }

    public navigateToFragment(fragment: string): void {
        if (isPlatformBrowser(this.platformId)) {
            this.router.navigate(['/'], { fragment }).then(() => {
                const el = document.getElementById(fragment);
                if (el) {
                    el.scrollIntoView({ behavior: 'smooth' });
                }
            }).catch(() => {
                // ignore navigation errors
            });
        } else {
            this.router.navigate(['/'], { fragment }).catch(() => { });
        }
        this.closeMenu();
    }

    public getCurrentPage(): string {
        if (isPlatformBrowser(this.platformId)) {
            return window.location.pathname;
        } else {
            return '/';
        }
    }

    public logout(): void {
        this.fetchService.customFetch('logout').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Successfully logged out.', 'success');
                    this.auth.isLoggedIn.set(false);
                    this.closeMenu();
                    setTimeout(() => {
                        location.href = '/';
                    }, 3000);
                }
            });
        }).catch((err) => {
            this.notificationService.showMessage('Logout request failed: ' + err.message, 'error');
        });
    }

    public adminLogout(): void {
        this.fetchService.customFetch('admins/logout').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Successfully logged out.', 'success');
                    this.adminAuth.isLoggedIn.set(false);
                    this.closeMenu();
                    setTimeout(() => {
                        location.href = '/';
                    }, 3000);
                }
            });
        }).catch((err) => {
            this.notificationService.showMessage('Logout request failed: ' + err.message, 'error');
        });
    }

    ngOnInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            // Get is logged in
            if (!location.pathname.startsWith('/admin') && !location.pathname.startsWith('/dashboard')) {
                this.fetchService.customFetch('login/status').then((response) => {
                    response.json().then((data) => {
                        if (data.success) {
                            if (data.data.isAdmin === true) {
                                this.adminAuth.isLoggedIn.set(true);
                            } else {
                                this.auth.isLoggedIn.set(true);
                            }
                        }
                    }).catch(() => {
                        this.auth.isLoggedIn.set(false);
                        this.adminAuth.isLoggedIn.set(false);
                    });
                }).catch(() => {
                    this.auth.isLoggedIn.set(false);
                    this.adminAuth.isLoggedIn.set(false);
                });
            }
        }
    }
}