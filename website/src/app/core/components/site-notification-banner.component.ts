import { Component, OnInit, inject } from "@angular/core";
import { SiteNotificationService } from "../services/siteNotification.service";

@Component({
    selector: 'app-site-notification-banner',
    template: `
        @if (siteNotificationService.unseenNotifications().length > 0) {
            <section class="site-notification-banner" aria-label="Site notifications">
                @for (notification of siteNotificationService.unseenNotifications(); track notification.id) {
                    <article class="site-notification-item {{ notification.severity }}">
                        <div class="site-notification-content">
                            <h3>{{ notification.title }}</h3>
                            <p>{{ notification.message }}</p>
                        </div>
                        <button type="button" class="site-notification-dismiss" (click)="dismiss(notification.id)">
                            Dismiss
                        </button>
                    </article>
                }
            </section>
        }
    `,
    styleUrls: ['../../CSS/site-notification-banner.component.css', '../../CSS/base.css']
})
export class SiteNotificationBannerComponent implements OnInit {
    protected readonly siteNotificationService = inject(SiteNotificationService);

    async ngOnInit(): Promise<void> {
        await this.siteNotificationService.loadActiveNotifications();
    }

    protected dismiss(notificationId: number): void {
        this.siteNotificationService.acknowledgeNotification(notificationId);
    }
}