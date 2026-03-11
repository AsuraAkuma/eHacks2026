import { AfterViewInit, Component, inject, PLATFORM_ID, ViewEncapsulation } from "@angular/core";
import { isPlatformBrowser } from "@angular/common";
import { ColorConverterService } from "./core/services/ColorConverter.service";
import { FetchService } from "./core/services/fetch.service";
import { Team } from "./core/services/team.service";
import { TeamMember } from "./core/services/teamMember.service";

@Component({
    selector: "app-teams",
    standalone: true,
    templateUrl: "./teams.html",
    styleUrls: ["./CSS/teams.css", "./CSS/base.css"],
    encapsulation: ViewEncapsulation.None
})
export class TeamsComponent implements AfterViewInit {
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly colorConverterService = inject(ColorConverterService);
    protected readonly fetchService = inject(FetchService);
    private teams: Team[] = [];
    private searchTimer: ReturnType<typeof setTimeout> | null = null;
    ngAfterViewInit() {
        if (isPlatformBrowser(this.platformId)) {
            const teamContainer = document.getElementById("teamsContainer");
            teamContainer?.addEventListener('change', (ev) => {
                // console.log("Search input changed");
            });
            // Fetch teams
            this.fetchService.customFetch(`teams`).then(response => {
                response.json().then((data: any) => {
                    if (data.success) {
                        // console.log("Fetched teams:", data.data);
                        this.teams = data.data;
                        this.generateTeams();
                    }
                });
            });

        }
    }

    searchTeams(ev: Event) {
        const input = ev.target as HTMLInputElement;
        const filter = input.value.toLowerCase();
        if (this.searchTimer) {
            // clear existing timer and restart debounce
            clearTimeout(this.searchTimer as unknown as number);
        }
        this.searchTimer = setTimeout(() => {
            this.generateTeams(filter);
            this.searchTimer = null;
        }, 500);
    }

    generateTeams(filter: string = "") {
        const teamContainer = document.getElementById("teamsContainer");
        let filteredTeams = this.teams;
        if (filter !== "" && filter != null) {
            filteredTeams = this.teams.filter(team => team.name.toLowerCase().includes(filter));

        }

        if (teamContainer) {
            teamContainer.innerHTML = "";
            let teamMembers = [];
            for (const team of filteredTeams) {
                // console.log("members for team:", team.name, team.members);
                teamMembers[team.id] = team.members.map((member: TeamMember) => {
                    const username = (member.privacyPublicName == false) ? member.altName : `${member.firstName} ${member.lastName}`;
                    const apiUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                        ? 'http://localhost:5507/api'
                        : 'https://ehacks.kurosan.dev/api';
                    const profilePictureUrl = (member.privacyPublicProfilePicture == false) ? member.altProfilePictureUrl : (member.profilePictureUrl) ? `${apiUrl}/registrations/${member.userId}/pfp` : member.altProfilePictureUrl;
                    return `
                    <div class="member-item">
                        <div class="member-avatar-background" style="background: ${member.altColorBackground};"></div>
                        <img class="member-avatar" src="${profilePictureUrl}" alt="${username}" style="${(member.privacyPublicProfilePicture == false || !member.profilePictureUrl) ? `filter: ${this.colorConverterService.hexToFilter(member.altColorForeground)};` : ''}" />
                        <span class="member-name">${username}</span>
                    </div>
                    `
                }).join('');
            }
            filteredTeams.forEach(team => {
                teamContainer.insertAdjacentHTML('beforeend', `
                    <div class="team-card">
                        <div class="team-header">
                            <h3 class="team-name">${team.name}</h3>
                            <span class="team-rank">#1</span>
                        </div>
                        <div class="team-stats">
                            <div class="stat">
                                <div class="stat-label">Members</div>
                                <div class="stat-value">${team.members.length}</div>
                            </div>
                            <div class="stat">
                                <div class="stat-label">Points</div>
                                <div class="stat-value">${team.totalPoints}</div>
                            </div>
                        </div>
                        <div class="team-members">
                            <h4>Members</h4>
                            ${teamMembers[team.id]}
                        </div>
                        <div class="team-repo">
                            <a href="${team.devpostLink}" class="btn-small">📱 Project</a>
                            <a href="${team.githubRepo}" class="btn-small">💻 Repo</a>
                        </div>
                    </div>
                `);
            });
        }
    }
}

