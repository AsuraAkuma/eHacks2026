import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationService } from './core/services/notification.service';
import { JudgeAuthService } from './core/services/judgeAuth.service';

@Component({
    selector: 'app-judge-login',
    templateUrl: './judge-login.html',
    styleUrls: ['./CSS/login.css', './CSS/base.css'],
    imports: []
})
export class JudgeLoginComponent {
    protected readonly judgeAuthService = inject(JudgeAuthService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly router = inject(Router);

    public isSubmitting: boolean = false;

    async onJudgeLoginSubmit(event: Event): Promise<void> {
        event.preventDefault();
        if (this.isSubmitting) {
            return;
        }

        const form = event.target as HTMLFormElement;
        const formData = new FormData(form);
        const code = String(formData.get('judgeCode') || '').trim();
        if (!code) {
            this.notificationService.showMessage('Judge code is required.', 'error');
            return;
        }

        this.isSubmitting = true;
        try {
            const result = await this.judgeAuthService.login(code);
            if (!result.success) {
                this.notificationService.showMessage(result.message, 'error');
                return;
            }

            this.notificationService.showMessage('Judge login successful.', 'success');
            this.router.navigate(['/judge/portal']);
        } finally {
            this.isSubmitting = false;
        }
    }
}
