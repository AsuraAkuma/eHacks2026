import { ChangeDetectorRef, Component, NgZone, OnDestroy, OnInit, PLATFORM_ID, inject } from "@angular/core";
import { isPlatformBrowser } from "@angular/common";
import { ActivatedRoute, Router } from "@angular/router";
import { DomSanitizer, SafeResourceUrl } from "@angular/platform-browser";
import { AdminAuthService } from "../core/services/adminAuth.service";
import { NotificationService } from "../core/services/notification.service";

@Component({
    selector: "app-admin-resume-viewer",
    templateUrl: "./resume-viewer.html",
    styleUrls: ["../CSS/adminDashboard.css", "../CSS/base.css"],
    imports: []
})
export class AdminResumeViewerComponent implements OnInit, OnDestroy {
    protected readonly adminAuthService = inject(AdminAuthService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly route = inject(ActivatedRoute);
    protected readonly router = inject(Router);
    protected readonly sanitizer = inject(DomSanitizer);
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly cdr = inject(ChangeDetectorRef);
    protected readonly ngZone = inject(NgZone);

    public resumeUrl: SafeResourceUrl | null = null;
    public downloadUrl: string = "";
    public userId: string = "";
    public isLoading: boolean = true;
    public viewerMessage: string = "";

    private objectUrl: string | null = null;

    private resolveRouteUserId(): string {
        const routeUserId = this.route.snapshot.paramMap.get('userId')
            || this.route.snapshot.paramMap.get('id')
            || '';
        return routeUserId.trim();
    }

    async ngOnInit(): Promise<void> {
        this.userId = this.resolveRouteUserId();

        if (!this.userId || this.userId.toLowerCase() === 'undefined' || this.userId.toLowerCase() === 'null') {
            this.isLoading = false;
            this.viewerMessage = 'Invalid participant id.';
            if (isPlatformBrowser(this.platformId)) {
                this.notificationService.showMessage('Invalid participant id', 'error');
                this.router.navigate(['/admin/dashboard']);
            }
            return;
        }

        if (!isPlatformBrowser(this.platformId)) {
            this.isLoading = false;
            return;
        }

        const isLoggedIn = await this.adminAuthService.fetchAdminData();
        if (!isLoggedIn) {
            this.isLoading = false;
            this.notificationService.showMessage('Please login to view resumes', 'error');
            this.router.navigate(['/admin/login']);
            return;
        }

        const apiUrl = window.location.hostname === 'localhost'
            ? 'http://localhost:5507/api'
            : 'https://ehacks.kurosan.dev/api';

        const rawResumeUrl = `${apiUrl}/resumes/${this.userId}`;
        this.downloadUrl = `${apiUrl}/resumes/${this.userId}/download`;
        await this.loadResumePreview(rawResumeUrl);
    }

    ngOnDestroy(): void {
        if (this.objectUrl) {
            URL.revokeObjectURL(this.objectUrl);
            this.objectUrl = null;
        }
    }

    private applyResumeUrl(url: SafeResourceUrl | null): void {
        this.ngZone.run(() => {
            this.resumeUrl = url;
            this.cdr.detectChanges();
        });
    }

    private setViewerMessage(message: string): void {
        this.ngZone.run(() => {
            this.viewerMessage = message;
            this.cdr.detectChanges();
        });
    }

    private revokeObjectUrl(): void {
        if (this.objectUrl) {
            URL.revokeObjectURL(this.objectUrl);
            this.objectUrl = null;
        }
    }

    private async loadResumePreview(rawResumeUrl: string): Promise<void> {
        this.isLoading = true;
        this.applyResumeUrl(null);
        this.setViewerMessage("");
        this.revokeObjectUrl();

        try {
            const response = await fetch(rawResumeUrl, {
                method: 'GET',
                credentials: 'include'
            });
            if (!response.ok) {
                this.setViewerMessage('Unable to load this resume preview. Please use the download button.');
                return;
            }

            const contentType = (response.headers.get('content-type') || '').toLowerCase();
            if (contentType.includes('application/pdf')) {
                const blob = await response.blob();
                this.objectUrl = URL.createObjectURL(blob);
                this.applyResumeUrl(this.sanitizer.bypassSecurityTrustResourceUrl(this.objectUrl));
                return;
            }

            const isWordDoc = contentType.includes('application/msword')
                || contentType.includes('officedocument.wordprocessingml.document');

            if (isWordDoc) {
                if (window.location.hostname === 'localhost') {
                    this.setViewerMessage('DOC/DOCX inline preview is not supported locally. Use download to open the file.');
                    return;
                }

                const officeViewerUrl = `https://view.officeapps.live.com/op/embed.aspx?src=${encodeURIComponent(rawResumeUrl)}`;
                this.applyResumeUrl(this.sanitizer.bypassSecurityTrustResourceUrl(officeViewerUrl));
                this.setViewerMessage('If the DOC/DOCX preview does not load, use the download button.');
                return;
            }

            const blob = await response.blob();
            this.objectUrl = URL.createObjectURL(blob);
            this.applyResumeUrl(this.sanitizer.bypassSecurityTrustResourceUrl(this.objectUrl));
            this.setViewerMessage('Preview format may vary by browser. Use download if needed.');
        } catch (error) {
            this.setViewerMessage('Error loading resume preview. Please use the download button.');
        } finally {
            this.isLoading = false;
            this.cdr.detectChanges();
        }
    }

    public goBack(): void {
        this.router.navigate(['/admin/dashboard']);
    }

    public downloadResume(): void {
        if (!isPlatformBrowser(this.platformId) || !this.downloadUrl) {
            return;
        }
        window.open(this.downloadUrl, '_blank');
    }
}
