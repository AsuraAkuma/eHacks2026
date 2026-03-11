import { Injectable } from '@angular/core';
import { FetchService } from './fetch.service';

export interface JudgeTeam {
    id: number;
    name: string;
    projectCategory: string | null;
    projectCategoryDisplay?: string;
}

export interface JudgeQuestion {
    id: string;
    label: string;
    description?: string;
}

export interface JudgeSubmission {
    id?: number;
    teamId: number;
    projectCategory?: string;
    answers: Record<string, number>;
    comments: string;
    isDraft: boolean;
    totalPoints?: number;
}

@Injectable({
    providedIn: 'root'
})
export class JudgePortalService {
    private readonly fetchService = new FetchService();

    private normalizeTeamsPayload(payload: any): JudgeTeam[] {
        if (Array.isArray(payload)) {
            return payload;
        }
        if (Array.isArray(payload?.data)) {
            return payload.data;
        }
        if (Array.isArray(payload?.teams)) {
            return payload.teams;
        }
        if (Array.isArray(payload?.data?.teams)) {
            return payload.data.teams;
        }
        return [];
    }

    async fetchTeams(): Promise<JudgeTeam[]> {
        const response = await this.fetchService.customFetch('judges/teams');
        const data = await response.json();
        if (!data?.success) {
            return [];
        }
        return this.normalizeTeamsPayload(data);
    }

    async fetchTeamStatus(): Promise<{ judged: JudgeTeam[]; notJudged: JudgeTeam[] }> {
        const response = await this.fetchService.customFetch('judges/teams/status');
        const data = await response.json();
        if (!data.success || !data.data) {
            return { judged: [], notJudged: [] };
        }
        return {
            judged: data.data.judged || [],
            notJudged: data.data.notJudged || []
        };
    }

    async fetchQuestions(projectCategory: string): Promise<{ category: string; questions: JudgeQuestion[] }> {
        const response = await this.fetchService.customFetch(`judges/questions/${encodeURIComponent(projectCategory)}`);
        const data = await response.json();
        if (!data.success || !data.data) {
            return { category: projectCategory, questions: [] };
        }
        return {
            category: data.data.projectCategory || projectCategory,
            questions: data.data.questions || []
        };
    }

    async fetchSubmission(teamId: number): Promise<JudgeSubmission | null> {
        const response = await this.fetchService.customFetch(`judges/submissions/${teamId}`);
        const data = await response.json();
        if (!data.success || !data.data) {
            return null;
        }
        return {
            id: data.data.id,
            teamId: data.data.teamId,
            projectCategory: data.data.projectCategory,
            answers: data.data.answers || {},
            comments: data.data.comments || '',
            isDraft: data.data.isDraft !== false,
            totalPoints: data.data.totalPoints || 0
        };
    }

    async saveDraft(payload: { teamId: number; answers: Record<string, number>; comments: string }): Promise<{ success: boolean; message: string }> {
        const response = await this.fetchService.customFetch('judges/submissions/draft', payload, 'POST');
        const data = await response.json();
        return {
            success: !!data.success,
            message: data.message || (data.success ? 'Draft saved successfully' : 'Failed to save draft')
        };
    }

    async submit(payload: { teamId: number; answers: Record<string, number>; comments: string }): Promise<{ success: boolean; message: string }> {
        const response = await this.fetchService.customFetch('judges/submissions/submit', payload, 'POST');
        const data = await response.json();
        return {
            success: !!data.success,
            message: data.message || (data.success ? 'Submission saved successfully' : 'Failed to submit evaluation')
        };
    }
}
