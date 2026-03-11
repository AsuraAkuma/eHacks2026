import { Injectable, signal, WritableSignal } from '@angular/core';
import { FetchService } from './fetch.service';

export interface JudgeSessionData {
    id: number;
    name: string;
    email: string;
    isActive?: boolean;
}

const JUDGE_AUTH_HASH_STORAGE_KEY = 'judgeAuthHash';

@Injectable({
    providedIn: 'root'
})
export class JudgeAuthService {
    private readonly fetchService = new FetchService();

    public isLoggedIn: WritableSignal<boolean> = signal(false);
    public judgeData: WritableSignal<JudgeSessionData | null> = signal(null);

    private setStoredAuthHash(hash: string | null): void {
        if (typeof window === 'undefined') {
            return;
        }

        if (!hash) {
            window.localStorage.removeItem(JUDGE_AUTH_HASH_STORAGE_KEY);
            return;
        }

        window.localStorage.setItem(JUDGE_AUTH_HASH_STORAGE_KEY, hash);
    }

    async login(code: string): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch('judges/login', { code }, 'POST');
            const data = await response.json();
            if (data.success) {
                this.isLoggedIn.set(true);
                this.judgeData.set(data.data || null);
                this.setStoredAuthHash(data?.data?.authHash || null);
            } else {
                this.setStoredAuthHash(null);
            }
            return {
                success: !!data.success,
                message: data.message || (data.success ? 'Judge login successful' : 'Judge login failed')
            };
        } catch (error) {
            this.setStoredAuthHash(null);
            return {
                success: false,
                message: 'Judge login failed'
            };
        }
    }

    async fetchJudgeData(): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch('judges/me');
            const data = await response.json();
            if (data.success) {
                this.judgeData.set(data.data || null);
                this.isLoggedIn.set(true);
                if (data?.data?.authHash) {
                    this.setStoredAuthHash(data.data.authHash);
                }
                return true;
            }
            this.judgeData.set(null);
            this.isLoggedIn.set(false);
            this.setStoredAuthHash(null);
            return false;
        } catch {
            this.judgeData.set(null);
            this.isLoggedIn.set(false);
            this.setStoredAuthHash(null);
            return false;
        }
    }

    async logout(): Promise<void> {
        try {
            await this.fetchService.customFetch('judges/logout', {}, 'POST');
        } finally {
            this.judgeData.set(null);
            this.isLoggedIn.set(false);
            this.setStoredAuthHash(null);
        }
    }
}
