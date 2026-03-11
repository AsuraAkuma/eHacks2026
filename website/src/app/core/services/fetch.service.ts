import { Injectable } from "@angular/core";

const JUDGE_AUTH_HASH_STORAGE_KEY = 'judgeAuthHash';

const apiUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
    ? 'http://localhost:5507/api'
    : 'https://ehacks.kurosan.dev/api';
@Injectable({ providedIn: 'root' })
export class FetchService {
    private readonly baseUrl: string = apiUrl;

    private getJudgeAuthHash(): string | null {
        if (typeof window === 'undefined') {
            return null;
        }
        return window.localStorage.getItem(JUDGE_AUTH_HASH_STORAGE_KEY);
    }

    public async customFetch(endPoint: string, data?: any, method: string = 'GET') {
        const url = `${this.baseUrl}/${endPoint}`;
        const judgeAuthHash = this.getJudgeAuthHash();
        const headers: Record<string, string> = {};
        if (judgeAuthHash) {
            headers['X-Judge-Auth'] = judgeAuthHash;
        }

        const options: RequestInit = {
            method,
            credentials: 'include',
            headers
        };

        if (data) {
            // Check if data is FormData
            if (data instanceof FormData) {
                options['body'] = data;
                // Don't set Content-Type header for FormData
            } else {
                headers['Content-Type'] = 'application/json';
                options['body'] = JSON.stringify(data);
            }
        }
        return fetch(url, options);
    }
}