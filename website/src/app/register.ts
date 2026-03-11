import { Component, inject } from "@angular/core";
import { EventDetailsService } from "./core/services/eventDetails.service";
import { FetchService } from "./core/services/fetch.service";
import { NotificationService } from "./core/services/notification.service";
import { FileUploadService } from "./core/services/fileUpload.service";
import { RouterLink } from "@angular/router";

@Component({
    selector: 'app-register',
    templateUrl: './register.html',
    styleUrls: ['./CSS/register.css', './CSS/base.css'],
    imports: [RouterLink]
})
export class RegisterComponent {
    protected readonly eventDetails = inject(EventDetailsService);
    protected readonly fetchService = inject(FetchService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly fileUploadService = inject(FileUploadService);
    // Component logic can be added here if needed
    onRegisterSubmit(ev: Event) {
        ev.preventDefault();
        const submitButton = document.getElementById('submit-btn') as HTMLButtonElement;
        submitButton.disabled = true; // Disable the button to prevent multiple submissions
        const form = ev.target as HTMLFormElement;
        const termsCheckbox = (document.getElementById('terms') as HTMLInputElement | null);
        if (!termsCheckbox) return;

        if (!termsCheckbox.checked) {
            // open the details if present so the user can read and check
            const details = document.querySelector('.terms-details') as HTMLDetailsElement | null;
            if (details) details.open = true;
            // focus the checkbox so user can toggle it
            termsCheckbox.focus();
            submitButton.disabled = false; // Re-enable the button if terms are not checked
            return;
        }
        const formData = new FormData(form);
        // convert resume file to base64 string
        this.fileUploadService.toBase64(formData.get('resume') as File).then((base64String) => {
            formData.set('resumeBase64', base64String);
            const shirtSizeNames = ['Small', 'Medium', 'Large', 'XLarge', 'XXLarge'];
            const data = {
                email: formData.get('email'),
                firstName: formData.get('firstName'),
                lastName: formData.get('lastName'),
                password: formData.get('password'),
                school: formData.get('school'),
                schoolYear: formData.get('schoolYear'),
                major: formData.get('major'),
                githubUsername: formData.get('githubUsername'),
                shirtSize: parseInt(formData.get('shirtSize') as string, 10),
                shirtSizeName: shirtSizeNames[parseInt(formData.get('shirtSize') as string, 10) - 1],
                needsTransport: formData.get('transportation') === 'on',
                allergies: formData.get('allergies'),
                resumeBase64: formData.get('resumeBase64'),
                // publicList: formData.get('publicList') === 'on'
            }
            this.fetchService.customFetch('registrations', data, 'POST')
                .then(response => {
                    if (response.ok) {
                        // Registration successful, redirect to dashboard or show success message
                        submitButton.disabled = false; // Re-enable the button
                        this.notificationService.showMessage('Registration successful!', 'success');
                        window.location.href = '/login';
                    } else {
                        // Handle registration error
                        this.notificationService.showMessage('Registration failed. Please try again.', 'error');
                        submitButton.disabled = false; // Re-enable the button
                    }
                }).catch(error => {
                    console.error('Error during registration:', error);
                    this.notificationService.showMessage('An error occurred. Please try again later.', 'error');
                    submitButton.disabled = false; // Re-enable the button  
                });
        }).catch(error => {
            console.error('Error reading resume file:', error);
            this.notificationService.showMessage('Failed to read resume file. Please try again.', 'error');
            submitButton.disabled = false; // Re-enable the button  
        });
    }

    onDetailsToggle(ev: Event) {
        const details = ev.target as HTMLDetailsElement;
        const termLabel = document.querySelector('.terms-label') as HTMLLabelElement | null;
        if (termLabel) {
            termLabel.style.flexDirection = (details.open) ? 'column' : 'row';
        }
    }
}