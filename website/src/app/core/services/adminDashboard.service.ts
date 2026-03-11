import { Injectable, signal, WritableSignal } from '@angular/core';
import { FetchService } from './fetch.service';

export interface DashboardStats {
    totalParticipants: number;
    activeTeams: number;
    registeredSponsors: number;
    checkedIn: number;
    transportNeeds: number;
}

export interface ParticipantData {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    school: string;
    shirtSizeId: number | null;
    shirtSizeName: string | null;
    shirtSizeAmount: number | null;
    major: string;
    schoolYear: string;
    needsTransport: boolean;
    allergies: string | null;
    checkedIn: boolean;
    checked_in?: boolean;
    resume: string;
    profilePictureUrl: string | null;
    altName: string;
    altProfilePictureUrl: string | null;
    altColorForeground: string | null;
    altColorBackground: string | null;
    privacyPublicName: boolean;
    privacyPublicProfilePicture: boolean;
}

export interface TeamData {
    id: number;
    name: string;
    inviteCode: string;
    totalPoints: number;
    githubRepo: string;
    devpostLink: string;
    lookingFor: string;
    requestStatus: string;
    projectCategory?: string | null;
    rank: number;
    members: any[];
}

export interface PlacementRow {
    teamId: number;
    teamName: string;
    challengePoints: number;
    judgePoints: number;
    totalPoints: number;
    placement: number;
}

export interface PlacementCommentRow {
    judgeId: number;
    judgeName: string;
    submittedAt: string | null;
    comments: string;
    totalPoints: number;
}

export interface JudgeData {
    id: number;
    name: string;
    email: string;
    loginCode: string;
    isActive: boolean;
    createdAt?: string;
    updatedAt?: string;
}

export interface JudgeQuestionData {
    id: number;
    projectCategory: string;
    projectCategoryDisplay?: string;
    questionKey: string;
    label: string;
    description?: string;
    displayOrder: number;
    isActive: boolean;
}

export interface SponsorData {
    sponsorId: number;
    sponsorName: string;
    sponsorLevel: number;
    sponsorLogoUrl: string;
    websiteUrl: string;
}

export interface ShirtInventory {
    sizeId: number;
    sizeName: string;
    sizeAmount: number;
    totalOrdered: number;
}

export interface MemberChallengeCompletionData {
    completionId: number;
    challengeId: number;
    challengeName: string;
    points: number;
    completionTime: string;
    description: string;
}

export interface TeamMemberChallengeProgressData {
    userId: number;
    firstName: string;
    lastName: string;
    isCaptain: boolean;
    isViceCaptain: boolean;
    completedChallenges: MemberChallengeCompletionData[];
}

export interface TeamChallengeProgressData {
    teamId: number;
    teamName: string;
    members: TeamMemberChallengeProgressData[];
}

@Injectable({
    providedIn: 'root'
})
export class AdminDashboardService {
    private readonly fetchService = new FetchService();

    public stats: WritableSignal<DashboardStats> = signal({
        totalParticipants: 0,
        activeTeams: 0,
        registeredSponsors: 0,
        checkedIn: 0,
        transportNeeds: 0
    });

    public participants: WritableSignal<ParticipantData[]> = signal([]);
    public teams: WritableSignal<TeamData[]> = signal([]);
    public sponsors: WritableSignal<SponsorData[]> = signal([]);
    public shirtInventory: WritableSignal<ShirtInventory[]> = signal([]);
    public judges: WritableSignal<JudgeData[]> = signal([]);
    public judgeQuestions: WritableSignal<JudgeQuestionData[]> = signal([]);
    public teamChallengeProgress: WritableSignal<TeamChallengeProgressData[]> = signal([]);
    public placements: WritableSignal<PlacementRow[]> = signal([]);
    public placementsHasSavedOrder: WritableSignal<boolean> = signal(false);

    private normalizePlacementComments(rows: any): PlacementCommentRow[] {
        if (!Array.isArray(rows)) {
            return [];
        }

        return rows.map((row: any) => {
            const rawComment = row?.comments ?? row?.comment ?? row?.additionalComments ?? row?.additional_comments ?? '';
            const normalizedComment = String(rawComment ?? '').trim();

            return {
                judgeId: Number(row?.judgeId ?? row?.judge_id ?? 0),
                judgeName: String(row?.judgeName ?? row?.judge_name ?? 'Unknown Judge'),
                submittedAt: row?.submittedAt ?? row?.submitted_at ?? null,
                comments: normalizedComment,
                totalPoints: Number(row?.totalPoints ?? row?.total_points ?? row?.points ?? 0)
            };
        }).filter((row) => row.comments.length > 0);
    }

    async fetchChallengeExplanationsHtml(): Promise<string> {
        const response = await this.fetchService.customFetch('admins/challenge-explanations');
        if (!response.ok) {
            throw new Error(`Failed to fetch challenge explanations (${response.status})`);
        }
        return await response.text();
    }

    async fetchDashboardStats(): Promise<void> {
        try {
            // Fetch all data in parallel
            const [participantsRes, teamsRes, sponsorsRes, transportRes] = await Promise.all([
                this.fetchService.customFetch('registrations'),
                this.fetchService.customFetch('teams'),
                this.fetchService.customFetch('sponsors'),
                this.fetchService.customFetch('registrations/transportCount')
            ]);

            const [participantsData, teamsData, sponsorsData, transportData] = await Promise.all([
                participantsRes.json(),
                teamsRes.json(),
                sponsorsRes.json(),
                transportRes.json()
            ]);

            this.stats.set({
                totalParticipants: participantsData.success ? participantsData.data.length : 0,
                activeTeams: teamsData.success ? teamsData.data.length : 0,
                registeredSponsors: sponsorsData.success ? sponsorsData.data.length : 0,
                checkedIn: participantsData.success
                    ? participantsData.data.filter((p: ParticipantData) => p.checkedIn === true || p.checked_in === true).length
                    : 0,
                transportNeeds: transportData.success ? transportData.data : 0
            });

        } catch (error) {
            console.error('Failed to fetch dashboard stats:', error);
        }
    }

    async fetchParticipants(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('registrations');
            const data = await response.json();

            if (data.success) {
                this.participants.set(data.data);
            }
        } catch (error) {
            console.error('Failed to fetch participants:', error);
        }
    }

    async fetchTeams(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('teams');
            const data = await response.json();

            if (data.success) {
                this.teams.set(data.data);
            }
        } catch (error) {
            console.error('Failed to fetch teams:', error);
        }
    }

    async fetchTeamChallengeProgress(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('admins/teams/challenges/completions');
            const data = await response.json();

            if (data.success) {
                this.teamChallengeProgress.set(data.data || []);
                return;
            }

            this.teamChallengeProgress.set([]);
        } catch (error) {
            console.error('Failed to fetch team challenge progress:', error);
            this.teamChallengeProgress.set([]);
        }
    }

    async fetchPlacements(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('admins/placements');
            const data = await response.json();

            if (data.success) {
                this.placementsHasSavedOrder.set(!!data.data?.hasSavedOrder);
                this.placements.set(data.data?.placements || []);
                return;
            }

            this.placementsHasSavedOrder.set(false);
            this.placements.set([]);
        } catch (error) {
            console.error('Failed to fetch placements:', error);
            this.placementsHasSavedOrder.set(false);
            this.placements.set([]);
        }
    }

    async savePlacementsOrder(order: Array<{ teamId: number; placement: number }>): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch('admins/placements/order', order, 'PUT');
            const data = await response.json();
            if (data.success) {
                this.placementsHasSavedOrder.set(!!data.data?.hasSavedOrder);
                this.placements.set(data.data?.placements || []);
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Placements saved successfully' : 'Failed to save placements')
            };
        } catch (error) {
            console.error('Failed to save placements order:', error);
            return {
                success: false,
                message: 'Failed to save placements'
            };
        }
    }

    async fetchPlacementComments(teamId: number): Promise<{ success: boolean; message: string; teamName?: string; comments: PlacementCommentRow[] }> {
        try {
            const response = await this.fetchService.customFetch(`admins/placements/${teamId}/comments`);
            const data = await response.json();
            if (data.success) {
                return {
                    success: true,
                    message: data.message || 'Comments loaded',
                    teamName: data.data?.teamName || data.data?.team_name,
                    comments: this.normalizePlacementComments(data.data?.comments ?? data.comments)
                };
            }

            return {
                success: false,
                message: data.message || 'Failed to load comments',
                comments: []
            };
        } catch (error) {
            console.error('Failed to fetch placement comments:', error);
            return {
                success: false,
                message: 'Failed to load comments',
                comments: []
            };
        }
    }

    async fetchSponsors(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('sponsors');
            const data = await response.json();

            if (data.success) {
                this.sponsors.set(data.data);
            }
        } catch (error) {
            console.error('Failed to fetch sponsors:', error);
        }
    }

    async createSponsor(sponsor: Omit<SponsorData, 'sponsorId'>): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch('sponsors', {
                name: sponsor.sponsorName,
                level: sponsor.sponsorLevel,
                logoUrl: sponsor.sponsorLogoUrl,
                website: sponsor.websiteUrl
            }, 'POST');

            const data = await response.json();
            if (data.success) {
                await this.fetchSponsors();
                return true;
            }
            return false;
        } catch (error) {
            console.error('Failed to create sponsor:', error);
            return false;
        }
    }

    async updateSponsor(sponsor: SponsorData): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch('sponsors', {
                sponsorId: sponsor.sponsorId,
                name: sponsor.sponsorName,
                level: sponsor.sponsorLevel,
                logoUrl: sponsor.sponsorLogoUrl,
                website: sponsor.websiteUrl
            }, 'PUT');

            const data = await response.json();
            if (data.success) {
                await this.fetchSponsors();
                return true;
            }
            return false;
        } catch (error) {
            console.error('Failed to update sponsor:', error);
            return false;
        }
    }

    async deleteSponsor(sponsorId: number): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch('sponsors', {
                sponsorId
            }, 'DELETE');

            const data = await response.json();
            if (data.success) {
                await this.fetchSponsors();
                return true;
            }
            return false;
        } catch (error) {
            console.error('Failed to delete sponsor:', error);
            return false;
        }
    }

    async fetchShirtInventory(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('shirtSizes');
            const data = await response.json();

            if (data.success) {
                this.shirtInventory.set(data.data);
            }
        } catch (error) {
            console.error('Failed to fetch shirt inventory:', error);
        }
    }

    async updateShirtSize(sizeId: number, newAmount: number): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch(`shirtSizes/${sizeId}`, {
                sizeAmount: newAmount
            }, 'PUT');

            const data = await response.json();
            if (data.success) {
                await this.fetchShirtInventory();
                return true;
            }
            return false;
        } catch (error) {
            console.error('Failed to update shirt size:', error);
            return false;
        }
    }

    async sendAnnouncementToParticipants(subject: string, message: string, recipientEmails: string[]): Promise<{ success: boolean; message: string; sentCount: number }> {
        try {
            const response = await this.fetchService.customFetch('admins/announcements/participants', {
                subject,
                message,
                recipientEmails
            }, 'POST');

            const data = await response.json();
            if (data.success) {
                return {
                    success: true,
                    message: data.message || 'Announcement sent successfully',
                    sentCount: data.data?.sentCount || 0
                };
            }

            return {
                success: false,
                message: data.message || 'Failed to send announcement',
                sentCount: 0
            };
        } catch (error) {
            console.error('Failed to send announcement:', error);
            return {
                success: false,
                message: 'Failed to send announcement',
                sentCount: 0
            };
        }
    }

    async fetchJudges(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('admins/judges');
            const data = await response.json();
            if (data.success) {
                this.judges.set(data.data || []);
            }
        } catch (error) {
            console.error('Failed to fetch judges:', error);
        }
    }

    async fetchJudgeQuestions(): Promise<void> {
        try {
            const response = await this.fetchService.customFetch('admins/judge-questions');
            const data = await response.json();
            if (data.success) {
                this.judgeQuestions.set(data.data || []);
            }
        } catch (error) {
            console.error('Failed to fetch judge questions:', error);
        }
    }

    async createJudge(payload: { name: string; email: string }): Promise<{ success: boolean; message: string; emailSent?: boolean }> {
        try {
            const response = await this.fetchService.customFetch('admins/judges', payload, 'POST');
            const data = await response.json();
            if (data.success) {
                await this.fetchJudges();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge created' : 'Failed to create judge'),
                emailSent: data.data?.emailSent
            };
        } catch (error) {
            console.error('Failed to create judge:', error);
            return {
                success: false,
                message: 'Failed to create judge'
            };
        }
    }

    async updateJudge(judgeId: number, payload: Partial<JudgeData>): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch(`admins/judges/${judgeId}`, payload, 'PUT');
            const data = await response.json();
            if (data.success) {
                await this.fetchJudges();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge updated' : 'Failed to update judge')
            };
        } catch (error) {
            console.error('Failed to update judge:', error);
            return {
                success: false,
                message: 'Failed to update judge'
            };
        }
    }

    async resendJudgeCode(judgeId: number): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch(`admins/judges/${judgeId}/resend-code`, {}, 'POST');
            const data = await response.json();
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge code sent' : 'Failed to send judge code')
            };
        } catch (error) {
            console.error('Failed to resend judge code:', error);
            return {
                success: false,
                message: 'Failed to resend judge code'
            };
        }
    }

    async updateTeamProjectCategory(teamId: number, projectCategory: string | null): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch(`admins/teams/${teamId}/category`, { projectCategory }, 'PUT');
            const data = await response.json();
            if (data.success) {
                await this.fetchTeams();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Team category updated' : 'Failed to update team category')
            };
        } catch (error) {
            console.error('Failed to update team category:', error);
            return {
                success: false,
                message: 'Failed to update team category'
            };
        }
    }

    async createJudgeQuestion(payload: { projectCategory: string; questionKey?: string; label: string; description?: string; displayOrder?: number }): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch('admins/judge-questions', payload, 'POST');
            const data = await response.json();
            if (data.success) {
                await this.fetchJudgeQuestions();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge question created' : 'Failed to create judge question')
            };
        } catch (error) {
            console.error('Failed to create judge question:', error);
            return {
                success: false,
                message: 'Failed to create judge question'
            };
        }
    }

    async updateJudgeQuestion(questionId: number, payload: Partial<JudgeQuestionData>): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch(`admins/judge-questions/${questionId}`, payload, 'PUT');
            const data = await response.json();
            if (data.success) {
                await this.fetchJudgeQuestions();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge question updated' : 'Failed to update judge question')
            };
        } catch (error) {
            console.error('Failed to update judge question:', error);
            return {
                success: false,
                message: 'Failed to update judge question'
            };
        }
    }

    async deleteJudgeQuestion(questionId: number): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch(`admins/judge-questions/${questionId}`, {}, 'DELETE');
            const data = await response.json();
            if (data.success) {
                await this.fetchJudgeQuestions();
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge question deleted' : 'Failed to delete judge question')
            };
        } catch (error) {
            console.error('Failed to delete judge question:', error);
            return {
                success: false,
                message: 'Failed to delete judge question'
            };
        }
    }

    async checkInParticipant(participantId: number): Promise<{ success: boolean; message: string; checkedIn?: boolean }> {
        try {
            const response = await this.fetchService.customFetch(`admins/registrations/${participantId}/check-in`, {}, 'PUT');
            const data = await response.json();
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Participant checked in' : 'Failed to check in participant'),
                checkedIn: data.data?.checkedIn
            };
        } catch (error) {
            console.error('Failed to check in participant:', error);
            return {
                success: false,
                message: 'Failed to check in participant'
            };
        }
    }

    async checkOutParticipant(participantId: number): Promise<{ success: boolean; message: string; checkedIn?: boolean }> {
        try {
            const response = await this.fetchService.customFetch(`admins/registrations/${participantId}/check-out`, {}, 'PUT');
            const data = await response.json();
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Participant checked out' : 'Failed to check out participant'),
                checkedIn: data.data?.checkedIn
            };
        } catch (error) {
            console.error('Failed to check out participant:', error);
            return {
                success: false,
                message: 'Failed to check out participant'
            };
        }
    }
}
