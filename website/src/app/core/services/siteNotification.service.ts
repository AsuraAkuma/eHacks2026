import { Injectable, PLATFORM_ID, WritableSignal, inject, signal } from "@angular/core";
import { isPlatformBrowser } from "@angular/common";
import { FetchService } from "./fetch.service";

type NotificationSeverity = 'low' | 'moderate' | 'high';

export interface SiteNotification {
    id: number;
    title: string;
    message: string;
    severity: NotificationSeverity;
    displayOrder: number;
}

interface ApiBaseResponse<T> {
    success: boolean;
    message: string;
    data: T;
}

@Injectable({ providedIn: 'root' })
export class SiteNotificationService {
    private readonly fetchService = inject(FetchService);
    private readonly platformId = inject(PLATFORM_ID);

    private readonly viewedCookieKey = 'ehacks_notifications_viewed';
    private readonly viewedAtCookieKey = 'ehacks_notifications_viewed_at';
    private readonly cookieLifetimeDays = 30;

    public activeNotifications: WritableSignal<SiteNotification[]> = signal([]);
    public unseenNotifications: WritableSignal<SiteNotification[]> = signal([]);
    public isLoading: WritableSignal<boolean> = signal(false);

    public async loadActiveNotifications(): Promise<void> {
        if (!isPlatformBrowser(this.platformId)) {
            this.activeNotifications.set([]);
            this.unseenNotifications.set([]);
            return;
        }

        this.isLoading.set(true);
        try {
            const response = await this.fetchService.customFetch('notifications/active');
            const payload = await response.json() as ApiBaseResponse<SiteNotification[]>;
            const notifications = this.normalizeNotifications(payload?.data);
            this.activeNotifications.set(notifications);
            this.unseenNotifications.set(this.computeUnseenNotifications(notifications));
        } catch (error) {
            this.activeNotifications.set([]);
            this.unseenNotifications.set([]);
        } finally {
            this.isLoading.set(false);
        }
    }

    public acknowledgeNotification(notificationId: number): void {
        if (!isPlatformBrowser(this.platformId)) {
            return;
        }

        const viewedIds = this.getViewedIds();
        if (!viewedIds.includes(notificationId)) {
            viewedIds.push(notificationId);
            this.writeViewedIds(viewedIds);
        }

        const updatedUnseen = this.unseenNotifications().filter((notification) => notification.id !== notificationId);
        this.unseenNotifications.set(updatedUnseen);
    }

    private normalizeNotifications(rawNotifications: unknown): SiteNotification[] {
        if (!Array.isArray(rawNotifications)) {
            return [];
        }

        return rawNotifications
            .map((entry): SiteNotification | null => {
                if (typeof entry !== 'object' || entry === null) {
                    return null;
                }

                const maybeId = (entry as { id?: unknown }).id;
                const maybeTitle = (entry as { title?: unknown }).title;
                const maybeMessage = (entry as { message?: unknown }).message;
                const maybeSeverity = (entry as { severity?: unknown }).severity;
                const maybeDisplayOrder = (entry as { displayOrder?: unknown }).displayOrder;

                if (typeof maybeId !== 'number' || typeof maybeTitle !== 'string' || typeof maybeMessage !== 'string') {
                    return null;
                }

                const severity = this.normalizeSeverity(maybeSeverity);
                const displayOrder = typeof maybeDisplayOrder === 'number' ? maybeDisplayOrder : 0;

                return {
                    id: maybeId,
                    title: maybeTitle,
                    message: maybeMessage,
                    severity,
                    displayOrder
                };
            })
            .filter((notification): notification is SiteNotification => notification !== null)
            .sort((a, b) => a.displayOrder - b.displayOrder || a.id - b.id);
    }

    private normalizeSeverity(rawSeverity: unknown): NotificationSeverity {
        if (typeof rawSeverity !== 'string') {
            return 'low';
        }

        const normalized = rawSeverity.toLowerCase();
        if (normalized === 'high' || normalized === 'moderate' || normalized === 'low') {
            return normalized;
        }

        return 'low';
    }

    private computeUnseenNotifications(activeNotifications: SiteNotification[]): SiteNotification[] {
        const viewedIds = new Set(this.getViewedIds());
        return activeNotifications.filter((notification) => !viewedIds.has(notification.id));
    }

    private writeViewedIds(viewedIds: number[]): void {
        const uniqueSortedIds = Array.from(new Set(viewedIds)).sort((a, b) => a - b);
        const expires = new Date();
        expires.setDate(expires.getDate() + this.cookieLifetimeDays);

        document.cookie = `${this.viewedCookieKey}=${encodeURIComponent(JSON.stringify(uniqueSortedIds))}; expires=${expires.toUTCString()}; path=/; SameSite=Lax${window.location.protocol === 'https:' ? '; Secure' : ''}`;
        document.cookie = `${this.viewedAtCookieKey}=${encodeURIComponent(new Date().toISOString())}; expires=${expires.toUTCString()}; path=/; SameSite=Lax${window.location.protocol === 'https:' ? '; Secure' : ''}`;
    }

    private getViewedIds(): number[] {
        if (!isPlatformBrowser(this.platformId)) {
            return [];
        }

        const rawCookie = this.readCookie(this.viewedCookieKey);
        if (!rawCookie) {
            return [];
        }

        try {
            const parsed = JSON.parse(decodeURIComponent(rawCookie)) as unknown;
            if (!Array.isArray(parsed)) {
                return [];
            }

            return parsed.filter((item): item is number => typeof item === 'number');
        } catch (error) {
            return [];
        }
    }

    private readCookie(cookieName: string): string | null {
        const cookieString = document.cookie;
        const entries = cookieString.split(';');
        for (const entry of entries) {
            const trimmedEntry = entry.trim();
            if (trimmedEntry.startsWith(`${cookieName}=`)) {
                return trimmedEntry.substring(cookieName.length + 1);
            }
        }

        return null;
    }
}