import { Component, inject } from "@angular/core";
import { NotificationService } from "../services/notification.service";

@Component({
    selector: 'app-notification',
    template: `
    @if(notificationService.notificationMessage() != null) {
        <div class="notification {{ notificationService.notificationStatus() }}">
            <p>{{ notificationService.notificationMessage() }}</p>
        </div>
    }
            `,
    styleUrls: ['../../CSS/notification.component.css', '../../CSS/base.css'],
})
export class NotificationComponent {
    protected readonly notificationService = inject(NotificationService);
}