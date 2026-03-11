import { ChangeDetectorRef, Component, OnDestroy, OnInit, inject, PLATFORM_ID } from "@angular/core";
import { isPlatformBrowser, NgClass } from "@angular/common";
import { AdminAuthService } from "../core/services/adminAuth.service";
import {
    AdminDashboardService,
    JudgeData,
    JudgeQuestionData,
    PlacementCommentRow,
    PlacementRow,
    ParticipantData,
    TeamChallengeProgressData,
    TeamMemberChallengeProgressData,
    TeamData
} from "../core/services/adminDashboard.service";
import { NotificationService } from "../core/services/notification.service";
import { Router } from "@angular/router";
import { DomSanitizer, SafeResourceUrl } from "@angular/platform-browser";

@Component({
    selector: "app-admin-dashboard",
    templateUrl: "./dashboard.html",
    styleUrls: ["../CSS/adminDashboard.css", "../CSS/base.css"],
    imports: [NgClass]
})
export class AdminDashboardComponent implements OnInit {
    protected readonly adminAuthService = inject(AdminAuthService);
    protected readonly adminDashboardService = inject(AdminDashboardService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly router = inject(Router);
    protected readonly sanitizer = inject(DomSanitizer);
    protected readonly cdr = inject(ChangeDetectorRef);
    public isAnnouncementConfirmOpen: boolean = false;
    public isAnnouncementSending: boolean = false;
    public announcementRecipients: ParticipantData[] = [];
    public selectedAnnouncementRecipients: ParticipantData[] = [];
    public selectedRecipientCount: number = 0;
    public filteredParticipants: ParticipantData[] = [];
    public participantSearchTerm: string = '';
    public participantStatusFilter: string = 'all';
    public participantTeamFilter: string = 'all';
    public teamChallengeSearchTerm: string = '';
    public teamChallengeCompletionFilter: string = 'all';
    public participantTeamOptions: Array<{ id: number; name: string }> = [];
    public readonly teamCategoryOptions: Array<{ value: string; label: string }> = [
        { value: 'mobile-apps', label: 'Mobile Apps' },
        { value: 'games', label: 'Games' },
        { value: 'websites', label: 'Websites' },
        { value: 'web-extensions', label: 'Web Extensions' }
    ];
    public isJudgeSubmitting: boolean = false;
    public isJudgeQuestionSubmitting: boolean = false;
    public isChallengeDocLoading: boolean = false;
    public challengeDocError: string = '';
    public challengeDocSafeUrl: SafeResourceUrl | null = null;
    public isJudgeQuestionEditModalOpen: boolean = false;
    public editingJudgeQuestionId: number | null = null;
    public editingJudgeQuestionKey: string = '';
    public editingJudgeQuestionLabel: string = '';
    public editingJudgeQuestionDescription: string = '';
    public editingJudgeQuestionDisplayOrder: string = '';
    public placementRows: PlacementRow[] = [];
    public hasUnsavedPlacementOrder: boolean = false;
    public isPlacementsSaving: boolean = false;
    public placementHasSavedOrder: boolean = false;
    public isPlacementCommentsModalOpen: boolean = false;
    public isPlacementCommentsLoading: boolean = false;
    public placementCommentsTeamName: string = '';
    public placementComments: PlacementCommentRow[] = [];
    public placementCommentsError: string = '';
    public collapsedQuestionCategories: Record<string, boolean> = {
        'mobile-apps': true,
        games: true,
        websites: true,
        'web-extensions': true
    };
    private pendingAnnouncement: { subject: string; message: string; recipientEmails: string[] } | null = null;
    private announcementForm: HTMLFormElement | null = null;
    private challengeDocBlobUrl: string | null = null;
    private readonly selectedRecipientEmails = new Set<string>();
    private participantTeamByUserId = new Map<number, number>();
    private initialPlacementTeamOrder: number[] = [];
    private draggingPlacementIndex: number | null = null;
    private draggingPlacementTeamId: number | null = null;
    public placementDragOverIndex: number | null = null;
    public placementDropLinePosition: 'above' | 'below' | null = null;

    private getAnnouncementConfirmOverlay(): HTMLElement | null {
        return document.getElementById('announcement-confirm-overlay');
    }

    private openAnnouncementConfirm(): void {
        const overlay = this.getAnnouncementConfirmOverlay();
        if (!overlay) {
            return;
        }
        overlay.style.display = 'flex';
        overlay.setAttribute('aria-hidden', 'false');
    }

    private forceCloseAnnouncementConfirm(): void {
        const overlay = this.getAnnouncementConfirmOverlay();
        if (!overlay) {
            return;
        }
        overlay.style.display = 'none';
        overlay.setAttribute('aria-hidden', 'true');
    }

    private normalizeEmail(email: string | null | undefined): string {
        return (email || '').trim().toLowerCase();
    }

    private refreshAnnouncementRecipients(): void {
        this.announcementRecipients = this.adminDashboardService
            .participants()
            .filter((participant) => !!participant.email && participant.email.trim().length > 0)
            .slice()
            .sort((a, b) => {
                const aName = `${a.firstName || ''} ${a.lastName || ''}`.trim().toLowerCase();
                const bName = `${b.firstName || ''} ${b.lastName || ''}`.trim().toLowerCase();
                return aName.localeCompare(bName);
            });
    }

    private syncSelectionWithAvailableRecipients(): void {
        const availableEmails = new Set(this.announcementRecipients.map((participant) => this.normalizeEmail(participant.email)));
        for (const email of Array.from(this.selectedRecipientEmails)) {
            if (!availableEmails.has(email)) {
                this.selectedRecipientEmails.delete(email);
            }
        }
    }

    private refreshSelectedAnnouncementRecipients(): void {
        this.selectedAnnouncementRecipients = this.announcementRecipients.filter((participant) =>
            this.selectedRecipientEmails.has(this.normalizeEmail(participant.email))
        );
        this.selectedRecipientCount = this.selectedRecipientEmails.size;
    }

    private refreshAnnouncementSelectionState(): void {
        this.refreshAnnouncementRecipients();
        this.syncSelectionWithAvailableRecipients();
        this.refreshSelectedAnnouncementRecipients();
    }

    private isParticipantCheckedIn(participant: ParticipantData): boolean {
        return participant.checkedIn === true || participant.checked_in === true;
    }

    private refreshParticipantTeamOptions(): void {
        this.participantTeamOptions = this.adminDashboardService
            .teams()
            .map((team) => ({ id: team.id, name: team.name }))
            .sort((a, b) => a.name.localeCompare(b.name));
    }

    private refreshParticipantTeamLookup(): void {
        this.participantTeamByUserId = new Map<number, number>();
        for (const team of this.adminDashboardService.teams()) {
            const members = Array.isArray(team.members) ? team.members : [];
            for (const member of members) {
                const userId = Number(member?.userId);
                if (!Number.isFinite(userId)) {
                    continue;
                }
                this.participantTeamByUserId.set(userId, team.id);
            }
        }
    }

    private applyParticipantFilters(): void {
        this.refreshParticipantTeamLookup();

        const searchTerm = this.participantSearchTerm.trim().toLowerCase();
        const selectedTeamId = Number(this.participantTeamFilter);

        this.filteredParticipants = this.adminDashboardService.participants().filter((participant) => {
            if (searchTerm) {
                const fullName = `${participant.firstName || ''} ${participant.lastName || ''}`.toLowerCase();
                const email = (participant.email || '').toLowerCase();
                if (!fullName.includes(searchTerm) && !email.includes(searchTerm)) {
                    return false;
                }
            }

            if (this.participantStatusFilter === 'checked_in' && !this.isParticipantCheckedIn(participant)) {
                return false;
            }
            if (this.participantStatusFilter === 'not_checked_in' && this.isParticipantCheckedIn(participant)) {
                return false;
            }

            if (this.participantTeamFilter !== 'all') {
                if (!Number.isFinite(selectedTeamId)) {
                    return false;
                }
                if (this.participantTeamByUserId.get(participant.id) !== selectedTeamId) {
                    return false;
                }
            }

            return true;
        });
    }

    private syncPlacementsFromService(): void {
        const serviceRows = this.adminDashboardService.placements() || [];
        this.placementHasSavedOrder = this.adminDashboardService.placementsHasSavedOrder();
        this.placementRows = serviceRows.map((row, index) => ({
            ...row,
            placement: index + 1
        }));
        this.initialPlacementTeamOrder = this.placementRows.map((row) => row.teamId);
        this.hasUnsavedPlacementOrder = false;
    }

    private refreshPlacementNumbersAndDirtyState(): void {
        this.placementRows = this.placementRows.map((row, index) => ({
            ...row,
            placement: index + 1
        }));
        const currentOrder = this.placementRows.map((row) => row.teamId);
        this.hasUnsavedPlacementOrder = currentOrder.length === this.initialPlacementTeamOrder.length
            && currentOrder.some((teamId, index) => teamId !== this.initialPlacementTeamOrder[index]);
    }

    private movePlacement(fromIndex: number, toIndex: number): void {
        if (fromIndex === toIndex) {
            return;
        }
        if (fromIndex < 0 || fromIndex >= this.placementRows.length) {
            return;
        }
        if (toIndex < 0 || toIndex >= this.placementRows.length) {
            return;
        }

        const rows = [...this.placementRows];
        const [moved] = rows.splice(fromIndex, 1);
        rows.splice(toIndex, 0, moved);
        this.placementRows = rows;
        this.refreshPlacementNumbersAndDirtyState();
    }

    public onParticipantsSearch(event: Event): void {
        this.participantSearchTerm = (event.target as HTMLInputElement).value || '';
        this.applyParticipantFilters();
    }

    public onParticipantsStatusFilterChange(event: Event): void {
        this.participantStatusFilter = (event.target as HTMLSelectElement).value || 'all';
        this.applyParticipantFilters();
    }

    public onParticipantsTeamFilterChange(event: Event): void {
        this.participantTeamFilter = (event.target as HTMLSelectElement).value || 'all';
        this.applyParticipantFilters();
    }

    public onTeamChallengeSearch(event: Event): void {
        this.teamChallengeSearchTerm = ((event.target as HTMLInputElement).value || '').trim().toLowerCase();
    }

    public onTeamChallengeCompletionFilterChange(event: Event): void {
        this.teamChallengeCompletionFilter = (event.target as HTMLSelectElement).value || 'all';
    }

    async ngOnInit(): Promise<void> {
        if (isPlatformBrowser(this.platformId)) {
            // Check if admin is logged in
            const isLoggedIn = await this.adminAuthService.fetchAdminData();

            if (!isLoggedIn) {
                this.notificationService.showMessage('Please login to access admin dashboard', 'error');
                this.router.navigate(['/admin/login']);
                return;
            }

            // Load dashboard data
            await this.loadDashboardData();
            await this.loadChallengeDocument();
            this.selectAllAnnouncementRecipients();
            this.refreshSelectedAnnouncementRecipients();
        }
    }

    ngOnDestroy(): void {
        this.cleanupChallengeDocBlobUrl();
    }

    public openChallengeDocInNewTab(): void {
        if (!this.challengeDocBlobUrl || !isPlatformBrowser(this.platformId)) {
            return;
        }
        window.open(this.challengeDocBlobUrl, '_blank', 'noopener,noreferrer');
    }

    private cleanupChallengeDocBlobUrl(): void {
        if (!this.challengeDocBlobUrl) {
            return;
        }
        URL.revokeObjectURL(this.challengeDocBlobUrl);
        this.challengeDocBlobUrl = null;
    }

    private async loadChallengeDocument(): Promise<void> {
        this.isChallengeDocLoading = true;
        this.challengeDocError = '';
        this.challengeDocSafeUrl = null;
        this.cleanupChallengeDocBlobUrl();

        try {
            const html = await this.adminDashboardService.fetchChallengeExplanationsHtml();
            const htmlBlob = new Blob([html], { type: 'text/html;charset=utf-8' });
            this.challengeDocBlobUrl = URL.createObjectURL(htmlBlob);
            this.challengeDocSafeUrl = this.sanitizer.bypassSecurityTrustResourceUrl(this.challengeDocBlobUrl);
        } catch (error) {
            console.error('Failed to load challenge explanations document:', error);
            this.challengeDocError = 'Unable to load challenge explanations. Please confirm you are logged in as an admin.';
        } finally {
            this.isChallengeDocLoading = false;
        }
    }

    async loadDashboardData(): Promise<void> {
        try {
            await Promise.all([
                this.adminDashboardService.fetchDashboardStats(),
                this.adminDashboardService.fetchParticipants(),
                this.adminDashboardService.fetchTeams(),
                this.adminDashboardService.fetchPlacements(),
                this.adminDashboardService.fetchTeamChallengeProgress(),
                this.adminDashboardService.fetchSponsors(),
                this.adminDashboardService.fetchShirtInventory(),
                this.adminDashboardService.fetchJudges(),
                this.adminDashboardService.fetchJudgeQuestions()
            ]);
            this.refreshAnnouncementSelectionState();
            this.refreshParticipantTeamOptions();
            this.applyParticipantFilters();
            this.syncPlacementsFromService();
        } catch (error) {
            console.error('Failed to load dashboard data:', error);
            this.notificationService.showMessage('Failed to load dashboard data', 'error');
        }
    }

    public isRecipientSelected(email: string): boolean {
        return this.selectedRecipientEmails.has(this.normalizeEmail(email));
    }

    public toggleRecipient(email: string, checked: boolean): void {
        const normalizedEmail = this.normalizeEmail(email);
        if (!normalizedEmail) {
            return;
        }
        if (checked) {
            this.selectedRecipientEmails.add(normalizedEmail);
            this.refreshSelectedAnnouncementRecipients();
            return;
        }
        this.selectedRecipientEmails.delete(normalizedEmail);
        this.refreshSelectedAnnouncementRecipients();
    }

    public selectAllAnnouncementRecipients(): void {
        this.refreshAnnouncementRecipients();
        this.selectedRecipientEmails.clear();
        this.announcementRecipients.forEach((participant) => {
            const normalizedEmail = this.normalizeEmail(participant.email);
            if (normalizedEmail) {
                this.selectedRecipientEmails.add(normalizedEmail);
            }
        });
        this.refreshSelectedAnnouncementRecipients();
    }

    public deselectAllAnnouncementRecipients(): void {
        this.selectedRecipientEmails.clear();
        this.refreshSelectedAnnouncementRecipients();
    }

    public switchAdminSection(sectionId: string, event: Event): void {
        event.preventDefault();
        // Hide all sections
        document.querySelectorAll('.admin-section').forEach(section => {
            section.classList.remove('active');
        });

        // Remove active class from all sidebar links
        document.querySelectorAll('.admin-link').forEach(link => {
            link.classList.remove('active');
        });

        // Show selected section
        const section = document.getElementById(sectionId);
        if (section) {
            section.classList.add('active');
        }
        if (event.target) {
            (event.target as HTMLElement).classList.add('active');
        }
    }

    async onLogout(): Promise<void> {
        await this.adminAuthService.logout();
        this.notificationService.showMessage('Logged out successfully', 'success');
        this.router.navigate(['/admin/login']);
    }

    // Sponsor management methods
    async onCreateSponsor(event: Event): Promise<void> {
        event.preventDefault();
        // TODO: Implement sponsor creation form
    }

    async onCreateJudge(event: Event): Promise<void> {
        event.preventDefault();
        if (this.isJudgeSubmitting) {
            return;
        }

        const form = event.target as HTMLFormElement;
        const formData = new FormData(form);
        const name = String(formData.get('judgeName') || '').trim();
        const email = String(formData.get('judgeEmail') || '').trim();

        if (!name || !email) {
            this.notificationService.showMessage('Judge name and email are required.', 'error');
            return;
        }

        this.isJudgeSubmitting = true;
        try {
            const result = await this.adminDashboardService.createJudge({ name, email });
            if (result.success) {
                form.reset();
                this.notificationService.showMessage(result.message, result.emailSent === false ? 'warning' : 'success');
                return;
            }
            this.notificationService.showMessage(result.message, 'error');
        } finally {
            this.isJudgeSubmitting = false;
        }
    }

    async onToggleJudgeActive(judge: JudgeData): Promise<void> {
        const result = await this.adminDashboardService.updateJudge(judge.id, { isActive: !judge.isActive });
        this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
    }

    async onResendJudgeCode(judgeId: number): Promise<void> {
        const result = await this.adminDashboardService.resendJudgeCode(judgeId);
        this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
    }

    async onCreateJudgeQuestion(event: Event): Promise<void> {
        event.preventDefault();
        if (this.isJudgeQuestionSubmitting) {
            return;
        }

        const form = event.target as HTMLFormElement;
        const formData = new FormData(form);
        const projectCategory = String(formData.get('questionProjectCategory') || '').trim();
        const questionKey = String(formData.get('questionKey') || '').trim();
        const label = String(formData.get('questionLabel') || '').trim();
        const description = String(formData.get('questionDescription') || '').trim();
        const displayOrderRaw = String(formData.get('questionDisplayOrder') || '').trim();
        const displayOrder = displayOrderRaw ? Number(displayOrderRaw) : undefined;

        if (!projectCategory || !label) {
            this.notificationService.showMessage('Project category and question label are required.', 'error');
            return;
        }

        this.isJudgeQuestionSubmitting = true;
        try {
            const result = await this.adminDashboardService.createJudgeQuestion({
                projectCategory,
                questionKey: questionKey || undefined,
                label,
                description,
                displayOrder: Number.isFinite(displayOrder) ? displayOrder : undefined
            });
            if (result.success) {
                form.reset();
            }
            this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
        } finally {
            this.isJudgeQuestionSubmitting = false;
        }
    }

    public getJudgeQuestionsByCategory(projectCategory: string): JudgeQuestionData[] {
        return this.adminDashboardService
            .judgeQuestions()
            .filter((question) => question.projectCategory === projectCategory)
            .slice()
            .sort((a, b) => (a.displayOrder || 0) - (b.displayOrder || 0));
    }

    public isQuestionCategoryCollapsed(projectCategory: string): boolean {
        return this.collapsedQuestionCategories[projectCategory] === true;
    }

    public toggleQuestionCategory(projectCategory: string): void {
        const current = this.collapsedQuestionCategories[projectCategory] === true;
        this.collapsedQuestionCategories[projectCategory] = !current;
    }

    onEditJudgeQuestion(question: JudgeQuestionData): void {
        this.editingJudgeQuestionId = question.id;
        this.editingJudgeQuestionKey = question.questionKey || '';
        this.editingJudgeQuestionLabel = question.label || '';
        this.editingJudgeQuestionDescription = question.description || '';
        this.editingJudgeQuestionDisplayOrder = String(question.displayOrder || '');
        this.isJudgeQuestionEditModalOpen = true;
    }

    onCancelJudgeQuestionEdit(): void {
        this.isJudgeQuestionEditModalOpen = false;
        this.editingJudgeQuestionId = null;
        this.editingJudgeQuestionKey = '';
        this.editingJudgeQuestionLabel = '';
        this.editingJudgeQuestionDescription = '';
        this.editingJudgeQuestionDisplayOrder = '';
    }

    onJudgeQuestionEditFieldChange(field: 'questionKey' | 'label' | 'description' | 'displayOrder', event: Event): void {
        const value = (event.target as HTMLInputElement).value;
        if (field === 'questionKey') {
            this.editingJudgeQuestionKey = value;
            return;
        }
        if (field === 'label') {
            this.editingJudgeQuestionLabel = value;
            return;
        }
        if (field === 'description') {
            this.editingJudgeQuestionDescription = value;
            return;
        }
        this.editingJudgeQuestionDisplayOrder = value;
    }

    async onSaveJudgeQuestionEdit(): Promise<void> {
        if (!this.editingJudgeQuestionId) {
            this.notificationService.showMessage('No question selected to update.', 'error');
            return;
        }

        const questionKey = this.editingJudgeQuestionKey.trim();
        const label = this.editingJudgeQuestionLabel.trim();
        const description = this.editingJudgeQuestionDescription.trim();
        const displayOrder = Number(this.editingJudgeQuestionDisplayOrder);

        if (!questionKey || !label) {
            this.notificationService.showMessage('Question key and label are required.', 'error');
            return;
        }
        if (!Number.isInteger(displayOrder) || displayOrder < 1) {
            this.notificationService.showMessage('Display order must be an integer greater than 0.', 'error');
            return;
        }

        const result = await this.adminDashboardService.updateJudgeQuestion(this.editingJudgeQuestionId, {
            questionKey,
            label,
            description,
            displayOrder
        });
        this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            this.onCancelJudgeQuestionEdit();
        }
    }

    async onDeleteJudgeQuestion(questionId: number): Promise<void> {
        if (!confirm('Delete this judge question?')) {
            return;
        }
        const result = await this.adminDashboardService.deleteJudgeQuestion(questionId);
        this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
    }

    async onTeamCategoryChange(team: TeamData, event: Event): Promise<void> {
        const categoryValue = (event.target as HTMLSelectElement).value;
        const normalizedSelection = this.normalizeTeamCategory(categoryValue);
        const currentCategory = this.normalizeTeamCategory(team.projectCategory);
        if (normalizedSelection === currentCategory) {
            return;
        }
        const result = await this.adminDashboardService.updateTeamProjectCategory(team.id, normalizedSelection);
        this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
    }

    public normalizeTeamCategory(category: string | null | undefined): string | null {
        if (!category) {
            return null;
        }
        const normalized = category.trim().toLowerCase();
        if (!normalized) {
            return null;
        }

        if (["mobile", "mobile-app", "mobile-apps", "mobile_apps", "mobile app", "mobile apps"].includes(normalized)) {
            return 'mobile-apps';
        }
        if (["game", "games"].includes(normalized)) {
            return 'games';
        }
        if (["website", "websites", "web", "site"].includes(normalized)) {
            return 'websites';
        }
        if (["web-extension", "web-extensions", "extension", "extensions", "web extension", "web extensions"].includes(normalized)) {
            return 'web-extensions';
        }

        return normalized;
    }

    public getTeamCategoryValue(category: string | null | undefined): string {
        return this.normalizeTeamCategory(category) || '';
    }

    public formatCategory(category: string | null | undefined): string {
        const normalized = this.normalizeTeamCategory(category);
        if (!normalized) {
            return 'Not Set';
        }
        const option = this.teamCategoryOptions.find((entry) => entry.value === normalized);
        return option?.label || normalized;
    }

    public formatCompletionDateTime(value: string | null | undefined): string {
        if (!value) {
            return 'Unknown time';
        }
        const date = new Date(value);
        if (Number.isNaN(date.getTime())) {
            return 'Unknown time';
        }
        return date.toLocaleString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    public getTeamCompletionCount(team: TeamChallengeProgressData): number {
        if (!team || !Array.isArray(team.members)) {
            return 0;
        }
        return team.members.reduce((total, member) => {
            const count = Array.isArray(member.completedChallenges) ? member.completedChallenges.length : 0;
            return total + count;
        }, 0);
    }

    public getDuplicateMemberNamesForChallenge(
        team: TeamChallengeProgressData,
        currentUserId: number,
        challengeId: number
    ): string[] {
        if (!team || !Array.isArray(team.members) || challengeId == null) {
            return [];
        }

        const duplicateNames: string[] = [];
        for (const member of team.members) {
            if (!member || member.userId === currentUserId) {
                continue;
            }

            const completedChallenges = Array.isArray(member.completedChallenges)
                ? member.completedChallenges
                : [];
            const hasChallenge = completedChallenges.some((challenge) => challenge.challengeId === challengeId);
            if (!hasChallenge) {
                continue;
            }

            const fullName = `${member.firstName || ''} ${member.lastName || ''}`.trim() || `User ${member.userId}`;
            duplicateNames.push(fullName);
        }

        return duplicateNames;
    }

    public getMemberDuplicateChallengeCount(
        team: TeamChallengeProgressData,
        member: TeamMemberChallengeProgressData
    ): number {
        if (!team || !member || !Array.isArray(member.completedChallenges)) {
            return 0;
        }

        const duplicateChallengeIds = new Set<number>();
        for (const challenge of member.completedChallenges) {
            const challengeId = challenge?.challengeId;
            if (challengeId == null) {
                continue;
            }

            const duplicateMembers = this.getDuplicateMemberNamesForChallenge(team, member.userId, challengeId);
            if (duplicateMembers.length > 0) {
                duplicateChallengeIds.add(challengeId);
            }
        }

        return duplicateChallengeIds.size;
    }

    public getFilteredTeamChallengeProgress(): TeamChallengeProgressData[] {
        const teams = this.adminDashboardService.teamChallengeProgress();
        const term = (this.teamChallengeSearchTerm || '').trim().toLowerCase();
        const completionFilter = this.teamChallengeCompletionFilter;

        return teams
            .map((team) => {
                const teamName = (team.teamName || '').toLowerCase();
                const teamMatches = !!term && teamName.includes(term);

                const filteredMembers = (team.members || [])
                    .map((member) => {
                        const fullName = `${member.firstName || ''} ${member.lastName || ''}`.trim().toLowerCase();
                        const memberNameMatches = !!term && fullName.includes(term);
                        const memberChallenges = Array.isArray(member.completedChallenges)
                            ? member.completedChallenges
                            : [];

                        let filteredChallenges = memberChallenges;
                        if (term && !teamMatches && !memberNameMatches) {
                            filteredChallenges = memberChallenges.filter((challenge) => {
                                const challengeName = (challenge.challengeName || '').toLowerCase();
                                const challengeDescription = (challenge.description || '').toLowerCase();
                                return challengeName.includes(term) || challengeDescription.includes(term);
                            });
                        }

                        if (term && !teamMatches && !memberNameMatches && filteredChallenges.length === 0) {
                            return null;
                        }

                        if (completionFilter === 'with' && filteredChallenges.length === 0) {
                            return null;
                        }
                        if (completionFilter === 'without' && filteredChallenges.length > 0) {
                            return null;
                        }

                        return {
                            ...member,
                            completedChallenges: filteredChallenges
                        };
                    })
                    .filter((member) => member !== null);

                if (!term && filteredMembers.length === 0) {
                    return null;
                }

                if (term && !teamMatches && filteredMembers.length === 0) {
                    return null;
                }

                return {
                    ...team,
                    members: filteredMembers
                } as TeamChallengeProgressData;
            })
            .filter((team) => team !== null);
    }

    public movePlacementUp(index: number): void {
        this.movePlacement(index, index - 1);
    }

    public movePlacementDown(index: number): void {
        this.movePlacement(index, index + 1);
    }

    public onPlacementDragStart(index: number, event: DragEvent): void {
        this.draggingPlacementIndex = index;
        this.draggingPlacementTeamId = this.placementRows[index]?.teamId ?? null;
        this.placementDragOverIndex = index;
        if (event.dataTransfer) {
            event.dataTransfer.effectAllowed = 'move';
            event.dataTransfer.setData('text/plain', String(index));
        }
    }

    public onPlacementDragOver(overIndex: number, event: DragEvent): void {
        event.preventDefault();
        if (event.dataTransfer) {
            event.dataTransfer.dropEffect = 'move';
        }

        if (this.draggingPlacementIndex == null) {
            return;
        }

        const rowRect = (event.currentTarget as HTMLElement | null)?.getBoundingClientRect();
        if (rowRect) {
            const midpoint = rowRect.top + (rowRect.height / 2);
            this.placementDropLinePosition = event.clientY < midpoint ? 'above' : 'below';
        } else {
            this.placementDropLinePosition = null;
        }

        this.placementDragOverIndex = overIndex;

        if (this.draggingPlacementIndex === overIndex) {
            return;
        }

        this.movePlacement(this.draggingPlacementIndex, overIndex);
        this.draggingPlacementIndex = overIndex;
    }

    public onPlacementDrop(dropIndex: number, event: DragEvent): void {
        event.preventDefault();

        // Rows are already shifted during dragover to preview placement.
        this.placementDragOverIndex = dropIndex;
        this.draggingPlacementIndex = null;
        this.draggingPlacementTeamId = null;
        this.placementDragOverIndex = null;
        this.placementDropLinePosition = null;
    }

    public onPlacementDragEnd(): void {
        this.draggingPlacementIndex = null;
        this.draggingPlacementTeamId = null;
        this.placementDragOverIndex = null;
        this.placementDropLinePosition = null;
    }

    public isPlacementRowBeingDragged(teamId: number): boolean {
        return this.draggingPlacementTeamId === teamId;
    }

    public isPlacementRowDropTarget(index: number): boolean {
        return this.placementDragOverIndex === index && this.draggingPlacementTeamId !== this.placementRows[index]?.teamId;
    }

    public isPlacementDropLineAbove(index: number): boolean {
        return this.isPlacementRowDropTarget(index) && this.placementDropLinePosition === 'above';
    }

    public isPlacementDropLineBelow(index: number): boolean {
        return this.isPlacementRowDropTarget(index) && this.placementDropLinePosition === 'below';
    }

    private getPlacementCommentsContainer(): HTMLElement | null {
        return document.getElementById('placement-comments-list');
    }

    private clearPlacementCommentsDom(): void {
        const container = this.getPlacementCommentsContainer();
        if (!container) {
            return;
        }
        container.innerHTML = '';
    }

    private renderPlacementCommentsToDom(comments: PlacementCommentRow[]): void {
        const container = this.getPlacementCommentsContainer();
        if (!container) {
            return;
        }

        container.innerHTML = '';

        for (const comment of comments) {
            const item = document.createElement('div');
            item.className = 'announcement-recipient-item';
            item.style.display = 'block';
            item.style.border = '1px solid var(--border-color)';
            item.style.borderRadius = '6px';
            item.style.marginBottom = '8px';
            item.style.padding = '10px';

            const header = document.createElement('div');
            header.style.display = 'flex';
            header.style.justifyContent = 'space-between';
            header.style.gap = '10px';
            header.style.marginBottom = '6px';

            const judgeName = document.createElement('strong');
            judgeName.style.color = 'var(--neon-cyan)';
            judgeName.textContent = comment.judgeName;

            const submittedAt = document.createElement('span');
            submittedAt.style.color = 'var(--text-muted)';
            submittedAt.style.fontSize = '0.85rem';
            submittedAt.textContent = this.formatCompletionDateTime(comment.submittedAt);

            header.appendChild(judgeName);
            header.appendChild(submittedAt);

            const body = document.createElement('div');
            body.style.color = 'var(--text-light)';
            body.style.whiteSpace = 'pre-wrap';
            body.textContent = comment.comments;

            const footer = document.createElement('div');
            footer.style.color = 'var(--text-muted)';
            footer.style.fontSize = '0.85rem';
            footer.style.marginTop = '6px';
            footer.textContent = `Submission Points: ${comment.totalPoints}`;

            item.appendChild(header);
            item.appendChild(body);
            item.appendChild(footer);
            container.appendChild(item);
        }
    }

    private renderPlacementCommentsWhenReady(comments: PlacementCommentRow[], attemptsLeft: number = 10): void {
        const container = this.getPlacementCommentsContainer();
        if (container) {
            this.renderPlacementCommentsToDom(comments);
            return;
        }

        if (attemptsLeft <= 0) {
            return;
        }

        // Wait for Angular to paint the non-loading branch that contains #placement-comments-list.
        setTimeout(() => this.renderPlacementCommentsWhenReady(comments, attemptsLeft - 1), 16);
    }

    public async onSavePlacementOrder(): Promise<void> {
        if (this.isPlacementsSaving || !this.hasUnsavedPlacementOrder) {
            return;
        }

        this.isPlacementsSaving = true;
        try {
            const payload = this.placementRows.map((row) => ({
                teamId: row.teamId,
                placement: row.placement
            }));

            const result = await this.adminDashboardService.savePlacementsOrder(payload);
            this.notificationService.showMessage(result.message, result.success ? 'success' : 'error');
            if (!result.success) {
                return;
            }

            this.syncPlacementsFromService();
        } finally {
            this.isPlacementsSaving = false;
        }
    }

    public async onViewPlacementComments(team: PlacementRow): Promise<void> {
        this.isPlacementCommentsModalOpen = true;
        this.isPlacementCommentsLoading = true;
        this.placementCommentsError = '';
        this.placementCommentsTeamName = team.teamName;
        this.placementComments = [];
        this.clearPlacementCommentsDom();

        try {
            const result = await this.adminDashboardService.fetchPlacementComments(team.teamId);
            if (!result.success) {
                this.placementCommentsError = result.message;
                this.isPlacementCommentsLoading = false;
                this.cdr.detectChanges();
                this.clearPlacementCommentsDom();
                return;
            }

            this.placementCommentsTeamName = result.teamName || team.teamName;
            this.placementComments = result.comments || [];
            this.isPlacementCommentsLoading = false;
            this.cdr.detectChanges();

            if (this.placementComments.length > 0) {
                this.renderPlacementCommentsWhenReady(this.placementComments);
            }
            return;
        } catch {
            this.placementCommentsError = 'Failed to load comments';
            this.isPlacementCommentsLoading = false;
            this.cdr.detectChanges();
            this.clearPlacementCommentsDom();
        } finally {
            if (this.isPlacementCommentsLoading) {
                this.isPlacementCommentsLoading = false;
                this.cdr.detectChanges();
            }
        }
    }

    public closePlacementCommentsModal(): void {
        this.isPlacementCommentsModalOpen = false;
        this.isPlacementCommentsLoading = false;
        this.placementCommentsError = '';
        this.placementCommentsTeamName = '';
        this.placementComments = [];
        this.clearPlacementCommentsDom();
    }

    async onUpdateSponsor(sponsor: any): Promise<void> {
        // TODO: Implement sponsor update
    }

    async onDeleteSponsor(sponsorId: number): Promise<void> {
        if (confirm('Are you sure you want to delete this sponsor?')) {
            const success = await this.adminDashboardService.deleteSponsor(sponsorId);
            if (success) {
                this.notificationService.showMessage('Sponsor deleted successfully', 'success');
            } else {
                this.notificationService.showMessage('Failed to delete sponsor', 'error');
            }
        }
    }

    async onSendAnnouncement(event: Event): Promise<void> {
        event.preventDefault();

        const form = event.target as HTMLFormElement;
        const formData = new FormData(form);
        const subject = String(formData.get('announcementSubject') || '').trim();
        const message = String(formData.get('announcementMessage') || '').trim();

        if (!subject || !message) {
            this.notificationService.showMessage('Subject and message are required', 'error');
            return;
        }

        if (this.announcementRecipients.length === 0) {
            this.notificationService.showMessage('No participants with email addresses were found.', 'error');
            return;
        }

        const selectedEmails = Array.from(this.selectedRecipientEmails);
        if (selectedEmails.length === 0) {
            this.notificationService.showMessage('Select at least one recipient before sending.', 'error');
            return;
        }

        this.refreshSelectedAnnouncementRecipients();
        this.pendingAnnouncement = { subject, message, recipientEmails: selectedEmails };
        this.announcementForm = form;
        this.isAnnouncementConfirmOpen = true;
        setTimeout(() => this.openAnnouncementConfirm(), 0);
    }

    public closeAnnouncementConfirm(): void {
        this.forceCloseAnnouncementConfirm();
        this.isAnnouncementConfirmOpen = false;
        this.isAnnouncementSending = false;
        this.pendingAnnouncement = null;
        this.announcementForm = null;
    }

    public async confirmSendAnnouncement(): Promise<void> {
        if (!this.pendingAnnouncement) {
            setTimeout(() => this.closeAnnouncementConfirm(), 0);
            return;
        }

        this.isAnnouncementSending = true;
        try {
            const result = await this.adminDashboardService.sendAnnouncementToParticipants(
                this.pendingAnnouncement.subject,
                this.pendingAnnouncement.message,
                this.pendingAnnouncement.recipientEmails
            );

            if (result.success) {
                setTimeout(() => {
                    if (this.announcementForm) {
                        this.announcementForm.reset();
                    }
                    this.forceCloseAnnouncementConfirm();
                    this.closeAnnouncementConfirm();
                    this.notificationService.showMessage(`Announcement sent to ${result.sentCount} participants.`, 'success');
                }, 0);
                return;
            }

            setTimeout(() => {
                this.isAnnouncementSending = false;
                this.notificationService.showMessage(result.message, 'error');
            }, 0);
        } catch (error) {
            console.error('Failed to send announcement:', error);
            setTimeout(() => {
                this.isAnnouncementSending = false;
                this.notificationService.showMessage('Failed to send announcement', 'error');
            }, 0);
        }
    }

    // Helper method to check permissions
    hasPermission(permission: string): boolean {
        return this.adminAuthService.hasPermission(permission);
    }

    public openResume(participantId: number): void {
        this.router.navigate(['/admin/resumes', participantId]);
    }

    private refreshCheckedInStats(): void {
        const participants = this.adminDashboardService.participants();
        const checkedInCount = participants.filter((participant) => this.isParticipantCheckedIn(participant)).length;
        const currentStats = this.adminDashboardService.stats();
        this.adminDashboardService.stats.set({
            ...currentStats,
            checkedIn: checkedInCount
        });
    }

    public viewParticipant(participantId: number): void {
        const modal = document.getElementById(`participant-modal-${participantId}`) as HTMLElement;
        if (!modal) return;
        const participant = this.adminDashboardService.participants().find(p => p.id === participantId);
        if (participant) {
            // Populate modal with participant details
            const resumeButton = document.getElementById(`view-resume-btn-${participantId}`) as HTMLButtonElement;
            const checkInOutButton = document.getElementById(`checkInOut-btn-${participantId}`) as HTMLButtonElement;

            if (resumeButton) {
                resumeButton.onclick = () => {
                    this.openResume(participant.id);
                };
            }
            if (checkInOutButton) {
                checkInOutButton.disabled = false;
                if (this.isParticipantCheckedIn(participant)) {
                    checkInOutButton.textContent = 'Check Out';
                    checkInOutButton.onclick = async () => {
                        checkInOutButton.disabled = true;
                        checkInOutButton.textContent = 'Checking Out...';
                        const result = await this.adminDashboardService.checkOutParticipant(participant.id);
                        if (result.success) {
                            participant.checkedIn = false;
                            this.refreshCheckedInStats();
                            this.applyParticipantFilters();
                            this.notificationService.showMessage(result.message, 'success');
                            this.viewParticipant(participant.id);
                        } else {
                            this.notificationService.showMessage(result.message, 'error');
                            checkInOutButton.disabled = false;
                            checkInOutButton.textContent = 'Check Out';
                        }
                    };
                } else {
                    checkInOutButton.textContent = 'Check In';
                    checkInOutButton.onclick = async () => {
                        checkInOutButton.disabled = true;
                        checkInOutButton.textContent = 'Checking In...';
                        const result = await this.adminDashboardService.checkInParticipant(participant.id);
                        if (result.success) {
                            participant.checkedIn = true;
                            this.refreshCheckedInStats();
                            this.applyParticipantFilters();
                            this.notificationService.showMessage(result.message, 'success');
                            this.viewParticipant(participant.id);
                        } else {
                            this.notificationService.showMessage(result.message, 'error');
                            checkInOutButton.disabled = false;
                            checkInOutButton.textContent = 'Check In';
                        }
                    };
                }
            }
        }
        modal.style.display = 'block';
    }
    public closeParticipantModel(participantId: number): void {
        const modal = document.getElementById(`participant-modal-${participantId}`) as HTMLElement;
        if (modal) {
            modal.style.display = 'none';
        }
    }

    public onExportParticipantsData(): void {
        const participants = this.adminDashboardService.participants();
        if (!participants || participants.length === 0) {
            this.notificationService.showMessage('No participant data available to export.', 'error');
            return;
        }

        const orderedTableColumns: Array<{ header: string; value: (participant: ParticipantData) => unknown }> = [
            {
                header: 'Resume',
                value: (participant) => {
                    if (!participant.resume || participant.resume.trim().length === 0) {
                        return '';
                    }
                    const apiBase = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                        ? 'http://localhost:5507/api'
                        : 'https://ehacks.kurosan.dev/api';
                    return `${apiBase}/resumes/${participant.id}`;
                }
            },
            { header: 'ID', value: (participant) => participant.id },
            { header: 'First Name', value: (participant) => participant.firstName },
            { header: 'Last Name', value: (participant) => participant.lastName },
            { header: 'Email', value: (participant) => participant.email },
            { header: 'School', value: (participant) => participant.school },
            { header: 'Major', value: (participant) => participant.major },
            { header: 'School Year', value: (participant) => participant.schoolYear },
            { header: 'Shirt Size', value: (participant) => participant.shirtSizeName || '' },
            { header: 'Allergies', value: (participant) => participant.allergies || 'None' },
            {
                header: 'Check-In',
                value: (participant) => this.isParticipantCheckedIn(participant) ? 'Checked In' : 'Not Checked In'
            }
        ];

        const headers = orderedTableColumns.map((column) => column.header);
        const escapeCsv = (value: unknown): string => {
            if (value === null || value === undefined) {
                return '';
            }
            const text = String(value).replace(/"/g, '""');
            return `"${text}"`;
        };

        const csvLines: string[] = [];
        csvLines.push(headers.map((header) => escapeCsv(header)).join(','));
        for (const participant of participants) {
            csvLines.push(orderedTableColumns.map((column) => escapeCsv(column.value(participant))).join(','));
        }

        const csvContent = `\uFEFF${csvLines.join('\n')}`;
        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        const dateStamp = new Date().toISOString().split('T')[0];
        link.href = url;
        link.download = `participants-export-${dateStamp}.csv`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);

        this.notificationService.showMessage('Participant data exported successfully.', 'success');
    }
}