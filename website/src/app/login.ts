import { Component, inject } from "@angular/core";
import { FetchService } from "./core/services/fetch.service";
import { NotificationService } from "./core/services/notification.service";
import { AuthService } from "./core/services/auth.service";
import { RouterLink } from "@angular/router";

@Component({
    selector: 'app-login',
    templateUrl: './login.html',
    styleUrls: ['./CSS/login.css', './CSS/base.css'],
    imports: [RouterLink]
})
export class LoginComponent {
    protected readonly fetchService = inject(FetchService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly authService = inject(AuthService);
    // Component logic can be added here if needed
    onLoginSubmit(ev: Event) {
        ev.preventDefault();
        const form = ev.target as HTMLFormElement;
        const formData = new FormData(form);
        const email = formData.get('email') as string;
        const password = formData.get('password') as string;
        this.fetchService.customFetch('login', { email, password }, 'POST').then(response => {
            response.json().then(data => {
                if (!data.success) {
                    this.notificationService.showMessage('Invalid email or password.', 'error');
                    return;
                }
                // Handle successful login, e.g., redirect to dashboard
                this.notificationService.showMessage('Login successful!', 'success');
                this.authService.isLoggedIn.set(true);
                window.location.href = '/dashboard';
            });
        }).catch(error => {
            // Handle login error, e.g., show error message
            this.notificationService.showMessage('Login failed. Please try again.', 'error');
            console.error('Login failed:', error);
        });
    }

    onForgotPasswordClick(): void {
        // Get email from input field
        // console.log('Forgot password clicked');
        const emailInput = document.getElementById('email') as HTMLInputElement;
        const email = emailInput.value;
        if (email === null || email.trim() === '' || !email.includes('@') || !email.includes('.')) {
            this.notificationService.showMessage('Please enter your email address.', 'warning');
            return;
        }
        this.fetchService.customFetch('login/forgotPassword', { email }, 'POST').then(response => {
            response.json().then(data => {
                if (!data.success) {
                    this.notificationService.showMessage('Failed to send password reset email.', 'error');
                    return;
                }
                this.notificationService.showMessage('Password reset email sent. Please check your inbox.', 'success');
            });
        }).catch(error => {
            this.notificationService.showMessage('Error sending password reset email. Please try again.', 'error');
            console.error('Forgot password error:', error);
        });
    }
}
