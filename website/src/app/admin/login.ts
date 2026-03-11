import { Component, inject } from "@angular/core";
import { FetchService } from "../core/services/fetch.service";

@Component({
    selector: 'admin-login',
    templateUrl: './login.html',
    styleUrls: ['../CSS/adminLogin.css'],
    imports: []
})
export class AdminLoginComponent {
    private fetchService: FetchService = inject(FetchService);
    // Component logic can be added here if needed
    onLoginSubmit(ev: Event) {
        ev.preventDefault();
        const form = ev.target as HTMLFormElement;
        const formData = new FormData(form);
        const email = formData.get('email') as string;
        const password = formData.get('password') as string;
        const loginReq = this.fetchService.customFetch('admins/login', { email, password }, 'POST');
        loginReq.then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    // Handle successful login, e.g., redirect to admin dashboard
                    window.location.href = '/admin/dashboard';
                } else {
                    // Handle login error, e.g., show error message
                    alert(data.message || 'Login failed. Please try again.');
                }
            });
        }).catch((error) => { });



    }
}