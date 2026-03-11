import { AfterViewInit, Component, inject, PLATFORM_ID } from "@angular/core";
import { FetchService } from "./core/services/fetch.service";
import { NotificationService } from "./core/services/notification.service";
import { isPlatformBrowser } from "@angular/common";

@Component({
    selector: "app-reset-password",
    templateUrl: "./resetPassword.html",
    styleUrls: ["./CSS/login.css", "./CSS/base.css"],
    imports: []
})
export class ResetPasswordComponent implements AfterViewInit {
    private token: string | null = null;
    private userId: string | null = null;
    protected readonly fetchService = inject(FetchService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly platformId = inject(PLATFORM_ID);
    public getToken(): string | null {
        if (this.token === null) {
            const urlParams = new URLSearchParams(window.location.search);
            this.token = urlParams.get('token');
        }
        return this.token;
    }
    public setToken(token: string | null): void {
        this.token = token;
    }
    public getUserId(): string | null {
        if (this.userId === null) {
            const urlParams = new URLSearchParams(window.location.search);
            this.userId = urlParams.get('userId');
        }
        return this.userId;
    }
    public setUserId(userId: string | null): void {
        this.userId = userId;
    }

    onResetPasswordSubmit(ev: Event) {
        ev.preventDefault();
        const submitButton = document.getElementById('submit-button') as HTMLButtonElement;
        const form = ev.target as HTMLFormElement;
        const formData = new FormData(form);
        const password = formData.get('password') as string;
        const confirmPassword = formData.get('confirmPassword') as string;
        if (password !== confirmPassword) {
            this.notificationService.showMessage('Passwords do not match.', 'error');
            submitButton.disabled = false;
            return;
        }
        const token = this.getToken();
        const userId = this.getUserId();
        if (!token || !userId) {
            this.notificationService.showMessage('Invalid or missing token/user ID.', 'error');
            submitButton.disabled = false;
            return;
        }
        // console.log('Resetting password for userId:', userId, 'with token:', token);
        this.fetchService.customFetch('login/resetPassword', { userId, resetToken: token, newPassword: password }, 'POST').then(response => {
            response.json().then(data => {
                if (!data.success) {
                    this.notificationService.showMessage('Failed to reset password. ' + (data.message || ''), 'error');
                    submitButton.disabled = false;
                    return;
                }
                this.notificationService.showMessage('Password reset successful! You can now log in with your new password.', 'success');
                setTimeout(() => {
                    window.location.href = '/login';
                }, 3000);
            });
        }).catch(error => {
            this.notificationService.showMessage('Error resetting password. Please try again.', 'error');
            console.error('Reset password error:', error);
            submitButton.disabled = false;
        });
    }

    ngAfterViewInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            // Get url params
            const urlParams = new URLSearchParams(window.location.search);
            const token = urlParams.get('token');
            const userId = urlParams.get('userId');
            this.setToken(token ? token : null);
            this.setUserId(userId ? userId : null);
        }
    }
}