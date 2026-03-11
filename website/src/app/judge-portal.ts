import { Component, NgZone, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationService } from './core/services/notification.service';
import { JudgeAuthService } from './core/services/judgeAuth.service';
import { JudgePortalService, JudgeQuestion, JudgeSubmission, JudgeTeam } from './core/services/judgePortal.service';

@Component({
    selector: 'app-judge-portal',
    templateUrl: './judge-portal.html',
    styleUrls: ['./CSS/judgePortal.css', './CSS/adminDashboard.css', './CSS/base.css'],
    imports: []
})
export class JudgePortalComponent implements OnInit {
    private readonly scoreCategories: Array<{ value: number; label: string }> = [
        { value: 0, label: 'Really dislike it' },
        { value: 3, label: 'Dislike it' },
        { value: 5, label: 'Meh' },
        { value: 8, label: 'Like it' },
        { value: 10, label: 'Love it' }
    ];

    private readonly allowedScoreValues = new Set<number>(this.scoreCategories.map((category) => category.value));

    protected readonly judgeAuthService = inject(JudgeAuthService);
    protected readonly judgePortalService = inject(JudgePortalService);
    protected readonly notificationService = inject(NotificationService);
    protected readonly router = inject(Router);
    protected readonly zone = inject(NgZone);

    public teams: JudgeTeam[] = [];
    public judgedTeams: JudgeTeam[] = [];
    public notJudgedTeams: JudgeTeam[] = [];
    public questions: JudgeQuestion[] = [];

    public selectedTeamId: number | null = null;
    public selectedCategory: string | null = null;
    public comments: string = '';
    public answers: Record<string, number> = {};

    public isLoading: boolean = false;
    public isQuestionsLoading: boolean = false;
    public isSavingDraft: boolean = false;
    public isSubmittingFinal: boolean = false;
    public showTeamStatusPanel: boolean = false;
    private readonly questionCache = new Map<string, JudgeQuestion[]>();
    private readonly inFlightQuestionRequests = new Map<string, Promise<JudgeQuestion[]>>();

    private escapeHtml(value: string): string {
        return value
            .replaceAll('&', '&amp;')
            .replaceAll('<', '&lt;')
            .replaceAll('>', '&gt;')
            .replaceAll('"', '&quot;')
            .replaceAll("'", '&#39;');
    }

    private setDisplayById(id: string, visible: boolean): void {
        const element = document.getElementById(id);
        if (!element) {
            return;
        }
        element.style.display = visible ? 'block' : 'none';
    }

    private setButtonState(id: string, disabled: boolean, label: string): void {
        const button = document.getElementById(id) as HTMLButtonElement | null;
        if (!button) {
            return;
        }
        button.disabled = disabled;
        button.textContent = label;
    }

    private renderTeamStatusLists(): void {
        const judgedContainer = document.getElementById('judge-status-judged-list');
        const notJudgedContainer = document.getElementById('judge-status-not-judged-list');

        if (judgedContainer) {
            if (this.judgedTeams.length === 0) {
                judgedContainer.innerHTML = '<div class="judge-status-empty">None yet</div>';
            } else {
                judgedContainer.innerHTML = this.judgedTeams
                    .map((team) => `<div class="judge-status-team">${this.escapeHtml(team.name || '')}</div>`)
                    .join('');
            }
        }

        if (notJudgedContainer) {
            if (this.notJudgedTeams.length === 0) {
                notJudgedContainer.innerHTML = '<div class="judge-status-empty">All teams judged</div>';
            } else {
                notJudgedContainer.innerHTML = this.notJudgedTeams
                    .map((team) => `<div class="judge-status-team">${this.escapeHtml(team.name || '')}</div>`)
                    .join('');
            }
        }
    }

    private renderQuestionInputs(): void {
        const list = document.getElementById('judge-question-list');
        if (!list) {
            return;
        }

        list.innerHTML = this.questions.map((question) => {
            const description = question.description
                ? `<p class="judge-question-description">${this.escapeHtml(question.description)}</p>`
                : '';
            const label = this.escapeHtml(question.label || question.id);
            const selectedScore = this.normalizeScoreToCategory(this.answers[question.id]);
            const categoryOptions = this.scoreCategories
                .map((category) => {
                    const selectedAttr = selectedScore === category.value ? ' selected' : '';
                    const safeLabel = this.escapeHtml(category.label);
                    return `<option value="${category.value}"${selectedAttr}>${safeLabel} (${category.value * 200} pts)</option>`;
                })
                .join('');
            return `
                <div class="form-group" style="margin-bottom: 16px;">
                    <label class="form-label" for="${this.escapeHtml(question.id)}">${label}</label>
                    ${description}
                    <select class="form-input" id="${this.escapeHtml(question.id)}">
                        ${categoryOptions}
                    </select>
                </div>
            `;
        }).join('');

        for (const question of this.questions) {
            const input = document.getElementById(question.id) as HTMLSelectElement | null;
            if (!input) {
                continue;
            }
            input.addEventListener('change', (event) => this.onScoreChange(question.id, event));
        }
    }

    private normalizeScoreToCategory(value: unknown): number {
        const score = typeof value === 'number' ? value : Number.NaN;
        if (this.allowedScoreValues.has(score)) {
            return score;
        }

        const fallback = 0;
        if (!Number.isFinite(score)) {
            return fallback;
        }

        let closest = this.scoreCategories[0].value;
        let smallestDistance = Math.abs(score - closest);
        for (const category of this.scoreCategories) {
            const distance = Math.abs(score - category.value);
            if (distance < smallestDistance) {
                smallestDistance = distance;
                closest = category.value;
            }
        }

        return closest;
    }

    private syncJudgeUi(): void {
        this.setDisplayById('judge-loading-teams', this.isLoading);
        this.setDisplayById('judge-no-teams', !this.isLoading && this.teams.length === 0);

        this.setDisplayById('judge-status-panel', this.showTeamStatusPanel);
        const toggleButton = document.getElementById('toggle-team-status-btn') as HTMLButtonElement | null;
        if (toggleButton) {
            toggleButton.textContent = this.showTeamStatusPanel ? 'Hide Judged Status' : 'Show Judged Status';
        }
        this.renderTeamStatusLists();

        const hasTeamWithoutCategory = !!this.selectedTeamId && !this.selectedCategory;
        this.setDisplayById('judge-no-category', hasTeamWithoutCategory);

        const showLoadingQuestions = !!this.selectedTeamId && !!this.selectedCategory && this.isQuestionsLoading;
        const showNoQuestions = !!this.selectedTeamId && !!this.selectedCategory && !this.isQuestionsLoading && this.questions.length === 0;
        const showQuestionForm = !!this.selectedTeamId && !!this.selectedCategory && !this.isQuestionsLoading && this.questions.length > 0;

        this.setDisplayById('judge-loading-questions', showLoadingQuestions);
        this.setDisplayById('judge-no-questions', showNoQuestions);
        this.setDisplayById('judge-question-form', showQuestionForm);

        if (showQuestionForm) {
            this.renderQuestionInputs();
            const commentsArea = document.getElementById('judge-comments') as HTMLTextAreaElement | null;
            if (commentsArea) {
                commentsArea.value = this.comments;
            }
        }

        this.setButtonState('judge-save-draft-btn', this.isSavingDraft || this.isSubmittingFinal,
            this.isSavingDraft ? 'Saving...' : 'Save Draft');
        this.setButtonState('judge-submit-final-btn', this.isSubmittingFinal || this.isSavingDraft,
            this.isSubmittingFinal ? 'Submitting...' : 'Submit Final');
    }

    private readCommentsFromDom(): void {
        const commentsArea = document.getElementById('judge-comments') as HTMLTextAreaElement | null;
        if (!commentsArea) {
            return;
        }
        this.comments = commentsArea.value || '';
    }

    private renderTeamSelectOptions(): void {
        const teamSelect = document.getElementById('judge-team-select') as HTMLSelectElement | null;
        if (!teamSelect) {
            return;
        }

        const placeholder = '<option value="">Select a team</option>';
        const options = this.teams
            .map((team) => {
                const category = team.projectCategoryDisplay || team.projectCategory || 'Not Set';
                return `<option value="${team.id}">${team.name} (${category})</option>`;
            })
            .join('');

        teamSelect.innerHTML = `${placeholder}${options}`;
        if (this.selectedTeamId != null) {
            teamSelect.value = String(this.selectedTeamId);
        }
    }

    private normalizeTeams(value: unknown): JudgeTeam[] {
        if (Array.isArray(value)) {
            return value as JudgeTeam[];
        }
        const candidate = value as { data?: unknown; teams?: unknown } | null;
        if (candidate && Array.isArray(candidate.data)) {
            return candidate.data as JudgeTeam[];
        }
        if (candidate && Array.isArray(candidate.teams)) {
            return candidate.teams as JudgeTeam[];
        }
        return [];
    }

    private applyDraftToDom(submission: JudgeSubmission | null): void {
        const commentsArea = document.getElementById('judge-comments') as HTMLTextAreaElement | null;
        const nextComments = submission?.comments || '';
        this.comments = nextComments;
        if (commentsArea) {
            commentsArea.value = nextComments;
        }

        for (const question of this.questions) {
            const scoreRaw = submission?.answers?.[question.id];
            const score = typeof scoreRaw === 'number' ? scoreRaw : Number.NaN;
            const normalizedScore = this.normalizeScoreToCategory(score);
            this.answers[question.id] = normalizedScore;

            const input = document.getElementById(question.id) as HTMLSelectElement | null;
            if (input) {
                input.value = String(normalizedScore);
            }
        }
    }

    private applyDraftToDomWithRetry(submission: JudgeSubmission | null, maxAttempts: number = 10, delayMs: number = 120): void {
        let attempts = 0;
        const tryApply = () => {
            attempts += 1;
            this.applyDraftToDom(submission);

            const commentsReady = !!document.getElementById('judge-comments');
            const allInputsReady = this.questions.every((question) => !!document.getElementById(question.id));
            if (commentsReady && allInputsReady) {
                return;
            }

            if (attempts < maxAttempts) {
                setTimeout(tryApply, delayMs);
            }
        };

        setTimeout(tryApply, 0);
    }

    private notifyAsync(message: string, type: 'success' | 'error' | 'warning' | 'info'): void {
        setTimeout(() => {
            this.notificationService.showMessage(message, type);
        }, 0);
    }

    private async fetchTeamsWithRetry(): Promise<JudgeTeam[]> {
        const firstAttempt = await this.judgePortalService.fetchTeams();
        if (firstAttempt.length > 0) {
            return firstAttempt;
        }

        await new Promise((resolve) => setTimeout(resolve, 250));
        return this.judgePortalService.fetchTeams();
    }

    async ngOnInit(): Promise<void> {
        const isLoggedIn = await this.judgeAuthService.fetchJudgeData();
        if (!isLoggedIn) {
            this.notificationService.showMessage('Please login as a judge first.', 'error');
            this.router.navigate(['/judge/login']);
            return;
        }

        await this.refreshTeamsAndStatus();
        this.preloadQuestionsForKnownCategories();
        this.syncJudgeUi();
    }

    private preloadQuestionsForKnownCategories(): void {
        const categories = new Set<string>();
        for (const team of this.teams) {
            if (team.projectCategory && team.projectCategory.trim()) {
                categories.add(team.projectCategory.trim().toLowerCase());
            }
        }

        for (const category of categories) {
            void this.getQuestionsForCategory(category, false);
        }
    }

    private async getQuestionsForCategory(category: string, showLoading: boolean): Promise<JudgeQuestion[]> {
        const normalized = category.trim().toLowerCase();
        if (!normalized) {
            return [];
        }

        const cached = this.questionCache.get(normalized);
        if (cached) {
            return cached;
        }

        const existingRequest = this.inFlightQuestionRequests.get(normalized);
        if (existingRequest) {
            if (showLoading) {
                this.isQuestionsLoading = true;
            }
            try {
                return await existingRequest;
            } finally {
                if (showLoading) {
                    this.isQuestionsLoading = false;
                }
            }
        }

        if (showLoading) {
            this.isQuestionsLoading = true;
        }

        const request = this.judgePortalService.fetchQuestions(normalized)
            .then((response) => {
                const list = response.questions || [];
                this.questionCache.set(normalized, list);
                return list;
            })
            .finally(() => {
                this.inFlightQuestionRequests.delete(normalized);
            });

        this.inFlightQuestionRequests.set(normalized, request);

        try {
            return await request;
        } finally {
            if (showLoading) {
                this.isQuestionsLoading = false;
            }
        }
    }

    private async refreshTeamsAndStatus(): Promise<void> {
        this.isLoading = true;
        this.syncJudgeUi();
        try {
            const [teamsResult, statusResult] = await Promise.allSettled([
                this.fetchTeamsWithRetry(),
                this.judgePortalService.fetchTeamStatus()
            ]);

            this.zone.run(() => {
                if (teamsResult.status === 'fulfilled') {
                    this.teams = [...this.normalizeTeams(teamsResult.value)];
                } else {
                    this.teams = [];
                    this.notificationService.showMessage('Failed to load teams for judging.', 'error');
                }

                if (statusResult.status === 'fulfilled') {
                    this.judgedTeams = statusResult.value.judged || [];
                    this.notJudgedTeams = statusResult.value.notJudged || [];

                    if (this.teams.length === 0) {
                        const mergedTeamsById = new Map<number, JudgeTeam>();
                        for (const team of this.notJudgedTeams) {
                            mergedTeamsById.set(team.id, team);
                        }
                        for (const team of this.judgedTeams) {
                            mergedTeamsById.set(team.id, team);
                        }
                        this.teams = Array.from(mergedTeamsById.values());
                    }
                } else {
                    this.judgedTeams = [];
                    this.notJudgedTeams = [];
                }

                this.renderTeamSelectOptions();
                this.syncJudgeUi();
            });
        } finally {
            this.zone.run(() => {
                this.isLoading = false;
                this.renderTeamSelectOptions();
                this.syncJudgeUi();
            });
        }
    }

    public toggleTeamStatusPanel(): void {
        this.showTeamStatusPanel = !this.showTeamStatusPanel;
        this.syncJudgeUi();
    }

    public async onTeamSelectionChange(event: Event): Promise<void> {
        const value = (event.target as HTMLSelectElement).value;
        const teamId = Number(value);
        if (!teamId || Number.isNaN(teamId)) {
            this.selectedTeamId = null;
            this.selectedCategory = null;
            this.questions = [];
            this.answers = {};
            this.comments = '';
            this.syncJudgeUi();
            return;
        }

        this.selectedTeamId = teamId;
        const team = this.teams.find(entry => entry.id === teamId) || null;
        const category = team?.projectCategory || null;
        this.selectedCategory = category;

        if (!category) {
            this.questions = [];
            this.answers = {};
            this.comments = '';
            this.isQuestionsLoading = false;
            this.notificationService.showMessage('This team does not have a project category set by admins yet.', 'warning');
            this.syncJudgeUi();
            return;
        }

        this.questions = await this.getQuestionsForCategory(category, true);

        this.answers = {};
        this.comments = '';
        for (const question of this.questions) {
            this.answers[question.id] = 0;
        }

        const existingSubmission = await this.judgePortalService.fetchSubmission(teamId);
        this.applyDraftToDomWithRetry(existingSubmission);
        this.syncJudgeUi();
    }

    public onScoreChange(questionId: string, event: Event): void {
        const value = Number((event.target as HTMLSelectElement).value);
        if (!this.allowedScoreValues.has(value)) {
            return;
        }
        this.answers[questionId] = value;
    }

    private hasTeamAndCategory(): boolean {
        if (!this.selectedTeamId) {
            this.notificationService.showMessage('Please select a team first.', 'error');
            return false;
        }
        if (!this.selectedCategory) {
            this.notificationService.showMessage('This team has no category assigned by admins.', 'error');
            return false;
        }
        return true;
    }

    private hasAllQuestionScores(): boolean {
        for (const question of this.questions) {
            const score = this.answers[question.id];
            if (!this.allowedScoreValues.has(score)) {
                return false;
            }
        }
        return true;
    }

    public async onSaveDraft(): Promise<void> {
        if (!this.hasTeamAndCategory()) {
            return;
        }

        this.readCommentsFromDom();
        this.isSavingDraft = true;
        this.syncJudgeUi();
        try {
            const result = await this.judgePortalService.saveDraft({
                teamId: this.selectedTeamId!,
                answers: this.answers,
                comments: this.comments
            });
            this.notifyAsync(result.message, result.success ? 'success' : 'error');
            if (result.success) {
                await this.refreshTeamsAndStatus();
            }
        } finally {
            setTimeout(() => {
                this.isSavingDraft = false;
                this.syncJudgeUi();
            }, 0);
        }
    }

    public async onSubmitFinal(): Promise<void> {
        if (!this.hasTeamAndCategory()) {
            return;
        }
        if (!this.hasAllQuestionScores()) {
            this.notificationService.showMessage('All questions must use one of the defined rating categories.', 'error');
            return;
        }

        this.readCommentsFromDom();
        this.isSubmittingFinal = true;
        this.syncJudgeUi();
        try {
            const result = await this.judgePortalService.submit({
                teamId: this.selectedTeamId!,
                answers: this.answers,
                comments: this.comments
            });
            this.notifyAsync(result.message, result.success ? 'success' : 'error');
            if (result.success) {
                await this.refreshTeamsAndStatus();
            }
        } finally {
            setTimeout(() => {
                this.isSubmittingFinal = false;
                this.syncJudgeUi();
            }, 0);
        }
    }

    public async onJudgeLogout(): Promise<void> {
        await this.judgeAuthService.logout();
        this.router.navigate(['/judge/login']);
    }
}
