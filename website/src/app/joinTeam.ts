import { Component, inject, OnInit, PLATFORM_ID, signal, WritableSignal } from "@angular/core";
import { FetchService } from "./core/services/fetch.service";
import { Team } from "./core/services/team.service";
import { isPlatformBrowser } from "@angular/common";
import { NotificationService } from "./core/services/notification.service";

@Component({
    selector: 'app-join-team',
    templateUrl: './joinTeam.html',
    styleUrls: ['./CSS/joinTeam.css', './CSS/base.css'],
})
export class JoinTeamComponent implements OnInit {
    private inviteCode: string = '';
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly fetchService = inject(FetchService);
    protected readonly notificationService = inject(NotificationService);
    public teamName: WritableSignal<string> = signal('Loading team name...');
    public teamLookingFor: WritableSignal<string> = signal('Loading team needs...');
    getInviteCode(): string {
        return this.inviteCode;
    }

    ngOnInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            this.onLoad();
        }
    }

    onLoad(): void {
        // Get invite code from URL path
        this.inviteCode = window.location.pathname.split('/').pop() || '';
        // console.log('Invite Code:', this.inviteCode);
        // Get Team Data from server using invite code  
        this.fetchService.customFetch('teams/invite/' + this.inviteCode).then((response) => {
            response.json().then((data) => {
                if (!data.success) {
                    this.notificationService.showMessage('Invalid or expired invite code.', 'error');
                    this.teamName.set('Invalid Invite Code');
                    this.teamLookingFor.set('N/A');
                    return;
                } else {
                    const team: Team = data.data as Team;
                    this.teamName.set(team.name);
                    this.teamLookingFor.set(team.lookingFor);
                }
            });
        });
    }

    requestToJoin(): void {
        const button = document.getElementById('accept-invite-btn') as HTMLButtonElement;
        button.disabled = true;
        button.innerText = 'Requesting...';
        this.fetchService.customFetch('teams/invite/' + this.inviteCode + '/request', {}, 'POST').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Request to join team sent successfully!', 'success');
                    setTimeout(() => {
                        window.location.href = '/dashboard';
                    }, 3000);
                } else {
                    this.notificationService.showMessage('Failed to send request to join team: ' + data.message, 'error');
                    button.disabled = false;
                    button.innerText = 'Request to Join';
                }
            });
        });
    }

}