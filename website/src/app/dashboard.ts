import { Component, ChangeDetectorRef, inject, OnInit, PLATFORM_ID, computed, WritableSignal, signal, Signal } from "@angular/core";
import { isPlatformBrowser, NgClass, NgStyle } from '@angular/common';
import { FetchService } from "./core/services/fetch.service";
import { Team, TeamService } from "./core/services/team.service";
import { NotificationService } from "./core/services/notification.service";
import { UserService } from "./core/services/user.service";
import { AuthService } from "./core/services/auth.service";
import { TeamMember, TeamMemberService } from "./core/services/teamMember.service";
import { LoaderService } from "./core/services/loader.service";
import { Challenge, ChallengesService } from "./core/services/challenges.service";
import { LoaderComponent } from "./core/components/loader.component";
import { FileUploadService } from "./core/services/fileUpload.service";
import { ColorConverterService } from "./core/services/ColorConverter.service";

interface TeamCheckInMember {
    userId: number;
    firstName: string;
    lastName: string;
    checkedIn: boolean;
    selected: boolean;
}

@Component({
    selector: "app-dashboard",
    templateUrl: "./dashboard.html",
    styleUrls: ["./CSS/dashboard.css", "./CSS/base.css"],
    imports: [LoaderComponent, NgStyle, NgClass]
})
export class DashboardComponent implements OnInit {
    private readonly fetchService: FetchService = new FetchService();
    protected readonly teamService = new TeamService();
    protected readonly notificationService = inject(NotificationService);
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly userService = inject(UserService);
    protected readonly authService = inject(AuthService);
    protected readonly cdr = inject(ChangeDetectorRef);
    protected readonly teamMemberService = inject(TeamMemberService);
    protected readonly loaderService = inject(LoaderService);
    protected readonly challengesService = inject(ChallengesService);
    protected readonly fileUploadService = inject(FileUploadService);
    protected readonly colorConverterService = inject(ColorConverterService);
    protected readonly completedCount = computed(() => this.challengesService.challengesCompleted().length + this.challengesService.challengesAvailable().length);
    public topTeamPoints: WritableSignal<number> = signal(0);
    public fillPercent: Signal<number> = computed(() => Math.min((this.teamService.teamData()?.totalPoints || 0) + (this.teamMemberService.points()) / this.topTeamPoints() * 100, 100));
    public pointsNeeded: Signal<number> = computed(() => Math.max(this.topTeamPoints() - ((this.teamService.teamData()?.totalPoints || 0) + this.teamMemberService.points()), 0));
    public availableTeams: WritableSignal<Team[]> = signal([]);
    public hasTeam: WritableSignal<boolean> = signal(false);
    public teamFormSubmitting: WritableSignal<boolean> = signal(false);
    public teamCheckInMembers: WritableSignal<TeamCheckInMember[]> = signal([]);
    public teamCheckInSubmitting: WritableSignal<boolean> = signal(false);
    switchSection(sectionId: string): void {
        const sections = document.querySelectorAll(".dashboard-section");
        sections.forEach((section) => {
            if (section.id === sectionId) {
                const sectionButton = document.getElementById(sectionId + "-button");
                const allButtons = document.querySelectorAll(".sidebar-link");
                section.classList.add("active");
                allButtons.forEach((button) => {
                    button.classList.remove("active");
                });
                if (sectionButton) {
                    sectionButton.classList.add("active");
                }
            } else {
                section.classList.remove("active");
            }
        });
    }

    toggleSetting(ev: Event): void {
        const element = ev.target as HTMLElement;
        element.classList.toggle('active');
        switch (element.id) {
            case 'publicName-toggle':
                this.userService.privacyPublicName.set(!this.userService.privacyPublicName());
                this.onPrivacyNameToggle(ev);
                break;
            case 'publicProfilePicture-toggle':
                this.userService.privacyPublicProfilePicture.set(!this.userService.privacyPublicProfilePicture());
                this.onPrivacyProfilePictureToggle(ev);
                break;
        }
    }

    ngOnInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            // console.log(this.loaderService.isLoaderShown())
            if (this.loaderService.isLoaderShown()) {
                const html = document.documentElement;
                html.style.overflowY = 'hidden';
            }
            this.onLoad();
        }
    }

    onLoad(): void {
        // Fetch user data (only on client)
        this.fetchService.customFetch('user/me').then((data) => {
            data.json().then((data) => {
                // console.log(data);
                if (!data.success) {
                    location.href = '/';
                    return;
                }
                this.userService.setUserData(data.data);
                this.userService.firstName.set(data.data.firstName);
                this.userService.lastName.set(data.data.lastName);
                this.userService.email.set(data.data.email);
                this.userService.school.set(data.data.school);
                this.userService.major.set(data.data.major);
                this.userService.githubUsername.set(data.data.githubUsername || '');
                this.userService.schoolYear.set(data.data.schoolYear);
                this.userService.shirtSizeId.set(data.data.shirtSize.sizeId);
                this.userService.shirtSizeName.set(data.data.shirtSize.sizeName);
                this.userService.allergies.set((data.data.allergies === '' || data.data.allergies == null) ? 'None' : data.data.allergies);
                this.userService.needsTransport.set(data.data.needsTransport ? true : false);
                this.userService.privacyPublicName.set(data.data.privacyPublicName ? true : false);
                this.userService.privacyPublicProfilePicture.set(data.data.privacyPublicProfilePicture ? true : false);
                const profilePictureUrl = data.data.profilePictureUrl as string | null;
                const altProfilePictureUrl = (data.data.altProfilePictureUrl || profilePictureUrl) as string | null;
                const hasCustomProfilePicture = !!profilePictureUrl && profilePictureUrl !== altProfilePictureUrl;
                this.userService.altForegroundColor.set(data.data.altColorForeground || '');
                this.userService.altBackgroundColor.set(data.data.altColorBackground || '');
                if (hasCustomProfilePicture) {
                    const apiUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                        ? 'http://localhost:5507/api'
                        : 'https://ehacks.kurosan.dev/api';
                    this.userService.profilePictureUrl.set(`${apiUrl}/registrations/${data.data.id}/pfp`);
                } else {
                    this.userService.profilePictureUrl.set(altProfilePictureUrl);
                }
                // console.log('Fetched user data:', data.data);
                this.authService.isLoggedIn.set(true);
                // Notify Angular that async state changed and view needs re-check
                this.cdr.markForCheck();
                // fetch user pfp
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to fetch user data.', 'error');
            console.error('Error fetching user data:', error);
        });
        // Fetch challenges and display them
        this.fetchService.customFetch('user/challenges').then((data) => {
            data.json().then((data) => {
                // console.log(data);
                if (!data.success) {
                    this.notificationService.showMessage('Failed to fetch challenges.', 'error');
                    return;
                }
                const seenCompletedIds = new Set<number | string>();
                const uniqueCompletedChallenges = data.data.filter((challenge: any) => {
                    const challengeId = challenge.challengeId;
                    if (challengeId == null || seenCompletedIds.has(challengeId)) {
                        return false;
                    }
                    seenCompletedIds.add(challengeId);
                    return true;
                });
                this.challengesService.setChallengesCompleted(uniqueCompletedChallenges.map((challenge: any) => new Challenge(challenge.challengeId, challenge.challengeName, challenge.description, challenge.points)));
                // Fetch available challenges only after completed challenges are in state,
                // so completed items are never shown as available.
                this.fetchUnavailableChallenges();
                this.fetchAvailableChallenges();
                // ensure view updates when the signal changes (in case outside Angular's change detection)
                this.cdr.detectChanges();
                const challengeList = document.getElementById('completed-challenges');
                if (challengeList && data.data.length === 0) {
                    challengeList.innerHTML = '';
                    const noChallengesElement = document.createElement('div');
                    noChallengesElement.innerHTML = `
                        <div
                            style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px; margin-bottom: 10px;">
                            <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                No completed challenges, do some and check back later!</p>
                        </div>
                        `;
                    challengeList.appendChild(noChallengesElement);
                } else {
                    if (challengeList) {
                        challengeList.innerHTML = '';
                        data.data.forEach((challenge: any) => {
                            const challengeElement = document.createElement('div');
                            challengeElement.innerHTML = `
                        <div
                            style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px;">
                            <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                ${challenge.challengeName}
                                <br>${challenge.description}</p>
                            <p style="color: var(--text-muted); font-size: 0.9rem;">+${challenge.points} points - ${new Date(challenge.completionTime).toLocaleString('en-US', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })}</p>
                        </div>
                        `;
                            challengeList.appendChild(challengeElement);
                        });
                    }
                }
            }).catch((error) => {
                this.notificationService.showMessage('Failed to fetch challenges.', 'error');
                console.error('Error fetching challenges:', error);
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to fetch challenges.', 'error');
            console.error('Error fetching challenges:', error);
            // Still attempt to load available challenges when completed fetch fails.
            this.fetchAvailableChallenges();
        });
        // Fetch team data
        this.fetchTeams();
        // Fetch team member data
        this.fetchService.customFetch(`user/teamMember`).then((teamMemberResponse) => {
            teamMemberResponse.json().then((teamMemberData) => {
                if (teamMemberData.success) {
                    this.teamMemberService.setTeamMemberData(teamMemberData.data);
                    this.teamMemberService.points.set(teamMemberData.data.points || 0);
                    this.teamMemberService.isCaptain.set(teamMemberData.data.isCaptain || false);
                    this.teamMemberService.isViceCaptain.set(teamMemberData.data.isViceCaptain || false);

                    this.cdr.markForCheck();
                    this.loaderService.hideLoader();
                }
            });
        });
        // Fetch team members
        this.teamService.getTeamMembers();
        // Fetch progress to victory
        this.fetchService.customFetch('teams/top/points').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.topTeamPoints.set(data.data.totalPoints);
                    this.cdr.detectChanges();
                }
            });
        });
        // Fetch available teams
        this.fetchService.customFetch('teams').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.availableTeams.set(data.data);
                    this.cdr.detectChanges();
                }
            });
        });
    }

    private fetchAvailableChallenges(): void {
        this.fetchService.customFetch('challenges').then((data) => {
            data.json().then((data) => {
                // console.log(data);
                if (!data.success) {
                    this.notificationService.showMessage('Failed to fetch available challenges.', 'error');
                    return;
                }
                const seenAvailableIds = new Set<number | string>();
                const uniqueChallenges = data.data.filter((challenge: any) => {
                    const challengeId = challenge.id;
                    if (challengeId == null || seenAvailableIds.has(challengeId)) {
                        return false;
                    }
                    seenAvailableIds.add(challengeId);
                    return true;
                });
                // Filter through challenges already completed by the user and other team members, so they don't show as available.
                const availableChallenges = uniqueChallenges.filter((challenge: any) => {
                    const userCompletedChallenges = this.challengesService.getChallengesCompleted();
                    const unavailableChallenges = this.challengesService.getChallengesUnavailable();
                    const completedList = Array.isArray(userCompletedChallenges) ? userCompletedChallenges : [];
                    const unavailableList = Array.isArray(unavailableChallenges) ? unavailableChallenges : [];
                    return !completedList.some((completed: any) => completed.id === challenge.id) &&
                        !unavailableList.some((unavailable: any) => unavailable.challengeId === challenge.id);
                });
                this.challengesService.setChallengesAvailable(availableChallenges.map((challenge: any) => new Challenge(challenge.id, challenge.name, challenge.description, challenge.points)));
                // ensure view updates when the signal changes (in case outside Angular's change detection)
                this.cdr.detectChanges();
                const unHiddenChallenges = availableChallenges.filter((challenge: any) => !challenge.hidden);
                const hiddenChallenges = availableChallenges.filter((challenge: any) => challenge.hidden);
                const unavailableChallenges = this.challengesService.getChallengesUnavailable();
                const challengeList = document.getElementById('available-challenges');
                const hiddenChallengeList = document.getElementById('hidden-challenges');
                const unavailableChallengeList = document.getElementById('unavailable-challenges');
                if (challengeList && hiddenChallengeList && unavailableChallengeList) {

                    challengeList.innerHTML = '';
                    hiddenChallengeList.innerHTML = '';
                    unavailableChallengeList.innerHTML = '';
                    if (unHiddenChallenges.length === 0) {
                        const noChallengesElement = document.createElement('div');
                        noChallengesElement.innerHTML = `
                        <div
                            style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px; margin-bottom: 10px;">
                            <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                No available challenges at the moment. Check back later!</p>
                        </div>
                        `;
                        challengeList.appendChild(noChallengesElement);
                    } else {
                        unHiddenChallenges.forEach((challenge: any) => {
                            const challengeElement = document.createElement('div');
                            challengeElement.innerHTML = `
                            <div
                                style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px;">
                                <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                    ${challenge.name}
                                    <br>${challenge.description}</p>
                                <p style="color: var(--text-muted); font-size: 0.9rem;">+${challenge.points} points</p>
                            </div>
                                    `;
                            challengeList.appendChild(challengeElement);
                        });
                    }
                    if (hiddenChallenges.length === 0) {
                        const noChallengesElement2 = document.createElement('div');
                        noChallengesElement2.innerHTML = `
                        <div
                            style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px; margin-bottom: 10px;">
                            <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                No available challenges at the moment. Check back later!</p>
                        </div>
                        `;
                        hiddenChallengeList.appendChild(noChallengesElement2);
                    } else {
                        hiddenChallenges.forEach((challenge: any) => {
                            const challengeElement = document.createElement('div');
                            challengeElement.innerHTML = `
                            <div
                                style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px;">
                                <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                    ${challenge.name}
                                    <br>???</p>
                                <p style="color: var(--text-muted); font-size: 0.9rem;">+${challenge.points} points</p>
                            </div>
                            `;
                            hiddenChallengeList.appendChild(challengeElement);
                        });
                    }
                    if (unavailableChallenges.length === 0) {
                        const noChallengesElement3 = document.createElement('div');
                        noChallengesElement3.innerHTML = `
                        <div
                            style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px; margin-bottom: 10px;">
                            <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                No available challenges at the moment. Check back later!</p>
                        </div>
                        `;
                        unavailableChallengeList.appendChild(noChallengesElement3);
                    } else {
                        console.log('unavailable challenges:', unavailableChallenges);
                        unavailableChallenges.forEach((challenge: any) => {
                            const challengeElement = document.createElement('div');
                            challengeElement.innerHTML = `
                            <div
                                style="background: rgba(0, 191, 255, 0.05); border-left: 4px solid var(--neon-electric-blue); padding: 15px; border-radius: 4px;">
                                <p style="color: var(--neon-electric-blue); font-weight: 600; margin-bottom: 5px;">
                                    ${challenge.challengeName}
                                    <br>${challenge.description}</p>
                                <p style="color: var(--text-muted); font-size: 0.9rem;">+${challenge.points} points</p>
                            </div>
                            `;
                            unavailableChallengeList.appendChild(challengeElement);
                        });
                    }

                }
            }).catch((error) => {
                this.notificationService.showMessage('Failed to fetch available challenges.', 'error');
                console.error('Error fetching available challenges:', error);
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to fetch available challenges.', 'error');
            console.error('Error fetching available challenges:', error);
        });
    }

    fetchUnavailableChallenges(): void {
        // Fetch challenges completed by other team members, which should be shown as unavailable to the user.
        this.fetchService.customFetch('user/team/challenges').then((data) => {
            data.json().then((data) => {
                const unavailableChallenges = Array.isArray(data?.data) ? data.data : [];
                this.challengesService.setChallengesUnavailable(unavailableChallenges);
            }).catch((error) => {
                this.notificationService.showMessage('Failed to fetch unavailable challenges.', 'error');
                console.error('Error fetching unavailable challenges:', error);
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to fetch unavailable challenges.', 'error');
            console.error('Error fetching unavailable challenges:', error);
        });
    }
    onTeamCreate(ev: Event): void {
        ev.preventDefault();
        if (this.teamFormSubmitting()) {
            return;
        }

        const form = ev.target as HTMLFormElement;
        const formData = new FormData(form);
        const teamData = {
            name: formData.get('teamName'),
            totalPoints: 0,
            githubRepo: formData.get('githubRepo'),
            devpostLink: formData.get('devpostLink'),
            lookingFor: formData.get('lookingFor'),
            requestStatus: formData.get('requestStatus')
        }
        if (this.hasTeam()) {
            // Edit existing team
            this.teamFormSubmitting.set(true);
            this.fetchService.customFetch(`teams/${this.teamService.teamData()!.id}`, teamData, 'PUT').then((response) => {
                response.json().then((data) => {
                    if (data.success) {
                        this.notificationService.showMessage('Team updated successfully!', 'success');
                        this.fetchTeams();
                        const html = document.documentElement;
                        html.style.overflowY = 'auto';
                        this.toggleTeamCreator();
                    }
                });
            }).catch((error) => {
                this.notificationService.showMessage('Failed to update team.', 'error');
                console.error('Error updating team:', error);
            }).finally(() => {
                this.teamFormSubmitting.set(false);
            });
            return;
        } else {
            this.teamFormSubmitting.set(true);
            this.fetchService.customFetch('teams', teamData, 'POST').then((response) => {
                response.json().then((data) => {
                    if (data.success) {
                        this.notificationService.showMessage('Team created successfully!', 'success');
                        this.fetchTeams();
                        const html = document.documentElement;
                        html.style.overflowY = 'auto';
                        this.toggleTeamCreator();
                    }
                });
            }).catch((error) => {
                this.notificationService.showMessage('Failed to create team.', 'error');
                console.error('Error creating team:', error);
            }).finally(() => {
                this.teamFormSubmitting.set(false);
            });
        }
    }

    toggleTeamCreator(): void {
        const teamCreator = document.getElementById('teamCreator');
        if (!teamCreator) return;
        const html = document.documentElement;
        if (!teamCreator.classList.contains('active')) {
            teamCreator.classList.add('active');
            html.style.overflowY = 'hidden';
        } else {
            teamCreator.classList.remove('active');
            html.style.overflowY = 'auto';
        }
    }
    editTeamToggle(): void {
        this.toggleTeamCreator();
        // Fetch current team data to pre-fill the form
        const teamNameInput = document.getElementById('teamName') as HTMLInputElement;
        const githubRepoInput = document.getElementById('githubRepo') as HTMLInputElement;
        const devpostLinkInput = document.getElementById('devpostLink') as HTMLInputElement;
        const lookingForInput = document.getElementById('lookingFor') as HTMLInputElement;
        const requestStatusInput = document.getElementById('requestStatus') as HTMLInputElement;
        const teamData = this.teamService.teamData();
        if (teamData) {
            teamNameInput.value = teamData.name;
            githubRepoInput.value = teamData.githubRepo;
            devpostLinkInput.value = teamData.devpostLink;
            lookingForInput.value = teamData.lookingFor || '';
            requestStatusInput.value = teamData.requestStatus || '';
        }
    }
    fetchTeams(): void {
        this.fetchService.customFetch(`user/team`).then((teamResponse) => {
            teamResponse.json().then((teamData) => {
                if (teamData.success) {
                    if (teamData.data === null) {
                        this.teamService.setTeamData(new Team());
                        this.hasTeam.set(false);
                        this.teamService.teamMembers.set([]);
                        this.teamService.joinRequests.set([]);
                        this.cdr.detectChanges();
                        return;
                    } else {
                        this.teamService.setTeamData(teamData.data);
                        const html = document.documentElement;
                        const teamCreator = document.getElementById('teamCreator');
                        if (teamCreator && teamData.data !== null && teamData.data.id != 0) {
                            teamCreator.classList.remove('active');
                            if (!this.loaderService.isLoaderShown()) {
                                html.style.overflowY = 'auto';
                            }
                        } else {
                            if (!this.loaderService.isLoaderShown()) {
                                html.style.overflowY = 'hidden';
                            }
                            if (teamCreator && teamCreator.classList.contains('active') == false) {
                                teamCreator.classList.add('active');
                            }
                        }
                        this.teamService.getTeamMembers();
                        this.teamService.getTeamPoints();
                        this.teamService.getJoinRequests();
                        this.hasTeam.set(true);
                        this.cdr.detectChanges();
                    }
                }
            });
        });
    }
    public leaveTeam = (): void => {
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;

        if (!confirm('Are you sure you want to leave your team?')) {
            return;
        }

        const leaveButton = document.getElementById('leaveTeamBtn') as HTMLButtonElement;
        if (leaveButton) {
            leaveButton.disabled = true;
            leaveButton.innerText = 'Leaving...';
        }

        this.fetchService.customFetch(`teams/${teamId}/leave`, {}, 'POST').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('You left the team successfully.', 'success');

                    this.teamService.setTeamData(new Team());
                    this.hasTeam.set(false);
                    this.teamService.teamMembers.set([]);
                    this.teamService.joinRequests.set([]);
                    this.teamMemberService.setTeamMemberData(new TeamMember(0, new Team(), 0, false, false, "", "", "", ""));
                    this.teamMemberService.points.set(0);
                    this.teamMemberService.isCaptain.set(false);
                    this.teamMemberService.isViceCaptain.set(false);
                    this.cdr.detectChanges();

                    this.fetchTeams();
                    this.fetchService.customFetch('teams').then((teamsResponse) => {
                        teamsResponse.json().then((teamsData) => {
                            if (teamsData.success) {
                                this.availableTeams.set(teamsData.data || []);
                                this.cdr.detectChanges();
                            }
                        });
                    });
                } else {
                    this.notificationService.showMessage(data.message || 'Failed to leave team.', 'error');
                }

                if (leaveButton) {
                    leaveButton.disabled = false;
                    leaveButton.innerText = 'Leave Team';
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to leave team.', 'error');
            console.error('Error leaving team:', error);
            if (leaveButton) {
                leaveButton.disabled = false;
                leaveButton.innerText = 'Leave Team';
            }
        });
    };
    copyInviteLink(): void {
        const teamData = this.teamService.teamData();
        if (teamData) {

            const inviteLink = `${location.origin}/joinTeam/${teamData.inviteCode}`;
            navigator.clipboard.writeText(inviteLink).then(() => {
                this.notificationService.showMessage('Invite link copied to clipboard!', 'success');
            }).catch((error) => {
                this.notificationService.showMessage('Failed to copy invite link.', 'error');
                console.error('Error copying invite link:', error);
            });
        }
    }
    copyTargetTeamInviteLink(teamId: number): void {
        const teamData = this.availableTeams().find(team => team.id === teamId);
        if (teamData) {

            const inviteLink = `${location.origin}/joinTeam/${teamData.inviteCode}`;
            navigator.clipboard.writeText(inviteLink).then(() => {
                this.notificationService.showMessage('Invite link copied to clipboard!', 'success');
            }).catch((error) => {
                this.notificationService.showMessage('Failed to copy invite link.', 'error');
                console.error('Error copying invite link:', error);
            });
        }
    }

    toggleTeamCheckInModal(): void {
        const modal = document.getElementById('teamCheckInModal');
        if (!modal) return;
        const html = document.documentElement;
        if (!modal.classList.contains('active')) {
            modal.classList.add('active');
            html.style.overflowY = 'hidden';
        } else {
            modal.classList.remove('active');
            html.style.overflowY = 'auto';
            this.teamCheckInSubmitting.set(false);
        }
    }

    openTeamCheckInModal(): void {
        if (!this.teamMemberService.isCaptain() && !this.teamMemberService.isViceCaptain()) {
            this.notificationService.showMessage('Only team leaders can manage team check-in.', 'error');
            return;
        }

        const members = this.teamService.teamMembers();
        if (!members || members.length === 0) {
            this.notificationService.showMessage('No team members found.', 'error');
            return;
        }

        this.teamCheckInMembers.set(members.map((member) => ({
            userId: member.userId,
            firstName: member.firstName,
            lastName: member.lastName,
            checkedIn: member.checkedIn === true,
            selected: true
        })));
        this.toggleTeamCheckInModal();
    }

    toggleTeamCheckInMemberSelection(userId: number): void {
        this.teamCheckInMembers.update((members) => members.map((member) =>
            member.userId === userId ? { ...member, selected: !member.selected } : member
        ));
    }

    selectAllTeamCheckInMembers(): void {
        this.teamCheckInMembers.update((members) => members.map((member) => ({ ...member, selected: true })));
    }

    deselectAllTeamCheckInMembers(): void {
        this.teamCheckInMembers.update((members) => members.map((member) => ({ ...member, selected: false })));
    }

    submitTeamCheckIn(checkedIn: boolean): void {
        if (this.teamCheckInSubmitting()) {
            return;
        }

        const teamId = this.teamService.teamData()?.id;
        if (!teamId) {
            this.notificationService.showMessage('No team found.', 'error');
            return;
        }

        const memberIds = this.teamCheckInMembers()
            .filter((member) => member.selected)
            .map((member) => member.userId);

        if (memberIds.length === 0) {
            this.notificationService.showMessage('Select at least one team member.', 'error');
            return;
        }

        this.teamCheckInSubmitting.set(true);
        const endpoint = checkedIn ? `teams/${teamId}/check-in` : `teams/${teamId}/check-out`;
        this.fetchService.customFetch(endpoint, { memberIds }, 'PUT').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage(data.message || (checkedIn ? 'Team members checked in.' : 'Team members checked out.'), 'success');
                    this.teamCheckInMembers.update((members) => members.map((member) =>
                        member.selected ? { ...member, checkedIn } : member
                    ));
                    this.teamService.getTeamMembers();
                } else {
                    this.notificationService.showMessage(data.message || 'Failed to update check-in status.', 'error');
                }
                this.teamCheckInSubmitting.set(false);
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to update check-in status.', 'error');
            console.error('Error updating team check-in status:', error);
            this.teamCheckInSubmitting.set(false);
        });
    }

    approveRequest(userId: number): void {
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;
        const targetButton = document.getElementById(`approve-request-${userId}`) as HTMLButtonElement;
        if (targetButton) {
            targetButton.disabled = true;
            targetButton.innerText = 'Approving...';
        }
        this.fetchService.customFetch(`teams/${teamId}/requests/${userId}/approve`, {}, 'POST').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Join request approved.', 'success');
                    this.teamService.getJoinRequests();
                    this.teamService.getTeamMembers();
                } else {
                    this.notificationService.showMessage('Failed to approve join request.', 'error');
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Approve';
                    }
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Error approving join request.', 'error');
            console.error('Error approving join request:', error);
            if (targetButton) {
                targetButton.disabled = false;
                targetButton.innerText = 'Approve';
            }
        });
    }
    rejectRequest(userId: number): void {
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;
        const targetButton = document.getElementById(`reject-request-${userId}`) as HTMLButtonElement;
        if (targetButton) {
            targetButton.disabled = true;
            targetButton.innerText = 'Rejecting...';
        }
        this.fetchService.customFetch(`teams/${teamId}/requests/${userId}/reject`, {}, 'POST').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Join request rejected.', 'success');
                    this.teamService.getJoinRequests();
                } else {
                    this.notificationService.showMessage('Failed to reject join request.', 'error');
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Deny';
                    }
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Error rejecting join request.', 'error');
            console.error('Error rejecting join request:', error);
            if (targetButton) {
                targetButton.disabled = false;
                targetButton.innerText = 'Deny';
            }
        });
    }

    editProfileToggle(): void {
        const profileEditor = document.getElementById('profileEditor');
        if (!profileEditor) return;
        const html = document.documentElement;
        if (!profileEditor.classList.contains('active')) {
            profileEditor.classList.add('active');
            html.style.overflowY = 'hidden';
        } else {
            profileEditor.classList.remove('active');
            html.style.overflowY = 'auto';
        }
    }

    onProfileEdit(ev: Event): void {
        ev.preventDefault();
        const saveButton = document.getElementById('profile-save-btn') as HTMLButtonElement;
        if (saveButton) {
            saveButton.disabled = true;
            saveButton.innerText = 'Saving...';
        }
        const form = ev.target as HTMLFormElement;
        const formData = new FormData(form);

        const profilePictureFile = formData.get('profilePicture') as File | null;
        const profilePictureToBase64Promise = profilePictureFile && profilePictureFile.size > 0
            ? this.fileUploadService.toBase64(profilePictureFile)
            : Promise.resolve('');

        profilePictureToBase64Promise.then((base64String) => {
            const userData: any = {
                id: this.userService.getUserData()!.id,
                firstName: formData.get('firstName'),
                lastName: formData.get('lastName'),
                email: formData.get('email'),
                school: formData.get('school'),
                major: formData.get('major'),
                githubUsername: formData.get('githubUsername'),
                schoolYear: formData.get('schoolYear'),
                shirtSize: Number(formData.get('shirtSize')),
                allergies: formData.get('allergies'),
                needsTransport: formData.get('needsTransport') === 'true' ? true : false,
            };
            if (base64String && base64String.trim().length > 0) {
                userData.profilePictureUrl = base64String;
            }
            this.fetchService.customFetch('registrations', userData, 'PUT').then((response) => {
                response.json().then((data) => {
                    // Ensure response contains a data payload before accessing properties
                    if (data.success) {
                        const shirtSizes = ["Small (S)", "Medium (M)", "Large (L)", "Extra Large (XL)", "Double Extra Large (XXL)"];
                        this.notificationService.showMessage('Profile updated successfully!', 'success');
                        this.userService.setUserData(userData as any);
                        this.userService.firstName.set(userData.firstName as string);
                        this.userService.lastName.set(userData.lastName as string);
                        this.userService.email.set(userData.email as string);
                        this.userService.school.set(userData.school as string);
                        this.userService.major.set(userData.major as string);
                        this.userService.githubUsername.set((userData.githubUsername as string) || '');
                        this.userService.schoolYear.set(userData.schoolYear as string);
                        this.userService.shirtSizeId.set(userData.shirtSize);
                        this.userService.shirtSizeName.set(shirtSizes[(userData.shirtSize as number) - 1]);
                        this.userService.allergies.set((userData.allergies === '' || userData.allergies == null) ? 'None' : userData.allergies as string);
                        this.userService.needsTransport.set(userData.needsTransport ? true : false);
                        this.userService.profilePictureUrl.set(userData.profilePictureUrl as string);
                        this.cdr.markForCheck();
                        this.editProfileToggle();
                        if (saveButton) {
                            saveButton.disabled = false;
                            saveButton.innerText = 'Save Changes';
                        }
                    } else {
                        this.notificationService.showMessage('Failed to update profile.', 'error');
                        console.error('Profile update response missing data:', data);
                    }
                });
            }).catch((error) => {
                this.notificationService.showMessage('Failed to update profile.', 'error');
                console.error('Error updating profile:', error);
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to update profile.', 'error');
            console.error('Error updating profile:', error);
        });
    }

    onPrivacyNameToggle(ev: Event): void {
        const isActive = (ev.target as HTMLElement).classList.contains('active');
        const userData = {
            id: this.userService.getUserData()!.id,
            privacyPublicName: isActive ? true : false,
        };
        this.fetchService.customFetch('registrations', userData, 'PUT').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.userService.privacyPublicName.set(isActive ? true : false);
                    this.notificationService.showMessage('Privacy setting updated successfully!', 'success');
                } else {
                    this.notificationService.showMessage('Failed to update privacy setting.', 'error');
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to update privacy setting.', 'error');
            console.error('Error updating privacy setting:', error);
        });
    }
    onPrivacyProfilePictureToggle(ev: Event): void {
        const isActive = (ev.target as HTMLElement).classList.contains('active');
        const userData = {
            id: this.userService.getUserData()!.id,
            privacyPublicProfilePicture: isActive ? true : false,
        };
        this.fetchService.customFetch('registrations', userData, 'PUT').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.userService.privacyPublicProfilePicture.set(isActive ? true : false);
                    this.notificationService.showMessage('Privacy setting updated successfully!', 'success');
                } else {
                    this.notificationService.showMessage('Failed to update privacy setting.', 'error');
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to update privacy setting.', 'error');
            console.error('Error updating privacy setting:', error);
        });
    }

    onChangePassword(ev: Event): void {
        ev.preventDefault();
        const targetButton = ev.target as HTMLButtonElement;
        targetButton.disabled = true;
        targetButton.innerText = 'Processing...';

        this.fetchService.customFetch('user/requestPasswordReset').then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Password reset link sent successfully!', 'success');
                    targetButton.disabled = false;
                    targetButton.innerText = 'Change Password';
                } else {
                    this.notificationService.showMessage(data.message || 'Failed to send password reset link.', 'error');
                    targetButton.disabled = false;
                    targetButton.innerText = 'Change Password';
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Failed to send password reset link.', 'error');
            console.error('Error sending password reset link:', error);
        });
    }

    promoteMember(ev: Event): void {
        ev.preventDefault();
        const target = ev.target as HTMLElement;
        const userId = target.id.split('-')[2];
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;
        const targetButton = document.getElementById(`promote-member-${userId}`) as HTMLButtonElement;
        if (targetButton) {
            targetButton.disabled = true;
            targetButton.innerText = 'Promoting...';
        }
        this.fetchService.customFetch(`teams/${teamId}/members/${userId}/promote`).then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Member promoted successfully.', 'success');
                    this.teamService.getTeamMembers();
                    this.fetchService.customFetch(`user/teamMember`).then((teamMemberResponse) => {
                        teamMemberResponse.json().then((teamMemberData) => {
                            if (teamMemberData.success) {
                                this.teamMemberService.setTeamMemberData(teamMemberData.data);
                                this.teamMemberService.points.set(teamMemberData.data.points || 0);
                                this.teamMemberService.isCaptain.set(teamMemberData.data.isCaptain || false);
                                this.teamMemberService.isViceCaptain.set(teamMemberData.data.isViceCaptain || false);

                                this.cdr.markForCheck();
                                this.loaderService.hideLoader();
                            }
                        });
                    });
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Promote';
                    }
                } else {
                    this.notificationService.showMessage('Failed to promote member.', 'error');
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Promote';
                    }
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Error promoting member.', 'error');
            console.error('Error promoting member:', error);
            if (targetButton) {
                targetButton.disabled = false;
                targetButton.innerText = 'Promote';
            }
        });
    }
    demoteMember(ev: Event): void {
        ev.preventDefault();
        const target = ev.target as HTMLElement;
        const userId = target.id.split('-')[2];
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;
        const targetButton = document.getElementById(`demote-member-${userId}`) as HTMLButtonElement;
        if (targetButton) {
            targetButton.disabled = true;
            targetButton.innerText = 'Demoting...';
        }
        this.fetchService.customFetch(`teams/${teamId}/members/${userId}/demote`).then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Member demoted successfully.', 'success');
                    this.teamService.getTeamMembers();
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Demote';
                    }
                } else {
                    this.notificationService.showMessage('Failed to demote member.', 'error');
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Demote';
                    }
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Error demoting member.', 'error');
            console.error('Error demoting member:', error);
            if (targetButton) {
                targetButton.disabled = false;
                targetButton.innerText = 'Demote';
            }
        });
    }
    kickMember(ev: Event): void {
        ev.preventDefault();
        const target = ev.target as HTMLElement;
        const userId = target.id.split('-')[2];
        const teamId = this.teamService.teamData()?.id;
        if (!teamId) return;
        const targetButton = document.getElementById(`kick-member-${userId}`) as HTMLButtonElement;
        if (targetButton) {
            targetButton.disabled = true;
            targetButton.innerText = 'Kicking...';
        }
        this.fetchService.customFetch(`teams/${teamId}/members/${userId}/kick`).then((response) => {
            response.json().then((data) => {
                if (data.success) {
                    this.notificationService.showMessage('Member kicked successfully.', 'success');
                    this.teamService.getTeamMembers();
                } else {
                    this.notificationService.showMessage('Failed to kick member.', 'error');
                    if (targetButton) {
                        targetButton.disabled = false;
                        targetButton.innerText = 'Kick';
                    }
                }
            });
        }).catch((error) => {
            this.notificationService.showMessage('Error kicking member.', 'error');
            console.error('Error kicking member:', error);
            if (targetButton) {
                targetButton.disabled = false;
                targetButton.innerText = 'Kick';
            }
        });
    }
}