import { Injectable, signal, WritableSignal } from "@angular/core";

@Injectable({ providedIn: 'root' })
export class NotificationService {
    public notificationMessage: WritableSignal<string | null> = signal(null);
    public notificationStatus: WritableSignal<'success' | 'error' | 'info' | 'warning'> = signal('info');

    showMessage(msg: string, status: 'success' | 'error' | 'info' | 'warning' = 'info'): void {
        this.notificationMessage.set(msg);
        this.notificationStatus.set(status);
        setTimeout(() => this.notificationMessage.set(null), 3000); // Hide after 3 seconds
    }
}