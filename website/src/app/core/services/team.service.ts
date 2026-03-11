import { ChangeDetectorRef, inject, Injectable, signal, WritableSignal } from "@angular/core";
import { FetchService } from "./fetch.service";
import { TeamMember } from "./teamMember.service";
export class Team {
    public id: number;
    public name: string;
    public inviteCode: string;
    public totalPoints: number = 0;
    public githubRepo: string;
    public devpostLink: string;
    public rank: number = 0;
    public members: TeamMember[] = [];
    public lookingFor: string = "";
    public requestStatus: string = "";

    constructor() {
        this.id = 0;
        this.name = "";
        this.inviteCode = "";
        this.totalPoints = 0;
        this.githubRepo = "";
        this.devpostLink = "";
        this.rank = 0;
        this.members = [];
        this.lookingFor = "";
        this.requestStatus = "";
    }
}

@Injectable({ providedIn: 'root' })
export class TeamService {
    public teamData: WritableSignal<Team | null> = signal(new Team());
    public teamMemberCount: WritableSignal<number> = signal(0);
    public teamMembers: WritableSignal<TeamMember[]> = signal([]);
    public joinRequests: WritableSignal<TeamMember[]> = signal([]);
    protected readonly fetchService = inject(FetchService);
    protected readonly cdr = inject(ChangeDetectorRef);

    getTeamData(): Team | null {
        return this.teamData();
    }
    setTeamData(data: Team): void {
        this.teamData.set(data);
    }

    constructor() {
    }
    public getTeamRank(): void {
        const current = this.teamData();
        if (!current || current.id === 0) return;
        if (current.rank === 0) {
            this.fetchService.customFetch('teams/' + current.id + '/rank').then((response) => {
                response.json().then((data) => {
                    const rankNum = typeof data.rank === 'number' ? data.rank : Number(data.rank);
                    if (!Number.isNaN(rankNum)) {
                        this.teamData.set({ ...current, rank: rankNum });
                        this.cdr.detectChanges();
                    }
                }).catch(() => { });
            }).catch(() => { });
        }
    }
    public getTeamMembers(): void {
        const current = this.teamData();
        // console.log('Fetching members for team:', current);
        if (!current || current.id === 0) return;
        this.fetchService.customFetch('teams/' + current.id + '/members').then((response) => {
            response.json().then((data) => {
                // console.log('Fetched team members:', data);
                const members = Array.isArray(data?.data) ? data.data.map((member: TeamMember) => {
                    let profilePictureUrl;
                    let altForegroundColor = '';
                    let altBackgroundColor = '';
                    if (member.profilePictureUrl && member.profilePictureUrl !== '') {
                        const apiUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                            ? 'http://localhost:5507/api'
                            : 'https://ehacks.kurosan.dev/api';
                        profilePictureUrl = `${apiUrl}/registrations/${member.userId}/pfp`;
                    } else {
                        profilePictureUrl = member.altProfilePictureUrl;
                        altBackgroundColor = member.altColorBackground;
                        altForegroundColor = member.altColorForeground;
                    }

                    return new TeamMember(member.userId, member.team, member.points, member.isCaptain, member.isViceCaptain, member.role, member.firstName, member.lastName, profilePictureUrl, altForegroundColor, altBackgroundColor, member.altProfilePictureUrl, member.altName, member.privacyPublicName, member.privacyPublicProfilePicture, member.checkedIn === true);
                }) : [];
                this.teamData.set({ ...current, members });
                this.teamMembers.set(members);
                this.teamMemberCount.set(members.length);
                // console.log('Updated team data with members:', this.teamData());
                this.cdr.detectChanges();
            }).catch(() => { });
        }).catch(() => { });
    }
    public getTeamPoints(): void {
        const current = this.teamData();
        if (!current || current.id === 0) return;
        this.fetchService.customFetch('teams/' + current.id + '/points').then((response) => {
            response.json().then((data) => {
                const pointsNum = typeof data.totalPoints === 'number' ? data.data : Number(data.data);
                if (!Number.isNaN(pointsNum)) {
                    this.teamData.set({ ...current, totalPoints: pointsNum });
                    this.cdr.detectChanges();
                    // console.log('Updated team points:', this.teamData());
                }
            }).catch(() => {
                // console.log('Failed to parse team points response');
            });
        }).catch(() => {
            // console.log('Failed to fetch team points');
        });
    }
    public getJoinRequests(): void {
        const current = this.teamData();
        if (!current || current.id === 0) return;
        this.fetchService.customFetch('teams/' + current.id + '/requests').then((response) => {
            response.json().then((data) => {
                // console.log('Fetched join requests:', data);
                const requests = Array.isArray(data?.data) ? data.data.map((member: TeamMember) => {
                    let profilePictureUrl;
                    let altForegroundColor = '';
                    let altBackgroundColor = '';
                    if (member.profilePictureUrl && member.profilePictureUrl !== '') {
                        const apiUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                            ? 'http://localhost:5507/api'
                            : 'https://ehacks.kurosan.dev/api';
                        profilePictureUrl = `${apiUrl}/registrations/${member.userId}/pfp`;
                    } else {
                        profilePictureUrl = member.altProfilePictureUrl;
                        altBackgroundColor = member.altColorBackground;
                        altForegroundColor = member.altColorForeground;
                    }

                    return new TeamMember(member.userId, member.team, member.points, member.isCaptain, member.isViceCaptain, member.role, member.firstName, member.lastName, profilePictureUrl, altForegroundColor, altBackgroundColor, member.altProfilePictureUrl, member.altName, member.privacyPublicName, member.privacyPublicProfilePicture, member.checkedIn === true);
                }) : [];
                this.joinRequests.set(requests);
                this.cdr.detectChanges();
            }).catch(() => { });
        }).catch(() => { });
    }
}