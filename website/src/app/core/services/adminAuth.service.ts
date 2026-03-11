import { Injectable, signal, WritableSignal } from '@angular/core';
import { FetchService } from './fetch.service';

export interface AdminPermissions {
    manageEventDetails: boolean;
    manageEventSchedule: boolean;
    manageSponsors: boolean;
    manageFaqs: boolean;
    manageAdmins: {
        viewAdmins: boolean;
        createAdmins: boolean;
        updateAdmins: boolean;
        deleteAdmins: boolean;
        viewAdminRoles: boolean;
        createAdminRoles: boolean;
        updateAdminRoles: boolean;
        deleteAdminRoles: boolean;
    };
    manageRegistrations: {
        viewRegistrations: boolean;
        viewPrivateInfo: boolean;
        createRegistrations: boolean;
        editRegistrations: boolean;
        deleteRegistrations: boolean;
        checkInAttendees: boolean;
        exportData: boolean;
    };
    manageCheckIn: boolean;
    viewAnalytics: boolean;
    manageJudges: {
        viewJudges: boolean;
        createJudges: boolean;
        editJudges: boolean;
        deleteJudges: boolean;
        assignJudges: boolean;
        exportJudgeData: boolean;
        viewScores: boolean;
        manageScoringCriteria: boolean;
    };
    manageShirts: boolean;
    manageEasterEggs: {
        viewEasterEggs: boolean;
        createEasterEggs: boolean;
        editEasterEggs: boolean;
        deleteEasterEggs: boolean;
        exportEasterEggData: boolean;
        viewEasterEggStats: boolean;
    };
}

export interface AdminData {
    adminId: number;
    email: string;
    permissions: AdminPermissions;
    roleIds: number[];
    changedPassword: boolean;
}

@Injectable({
    providedIn: 'root'
})
export class AdminAuthService {
    private readonly fetchService = new FetchService();

    public isLoggedIn: WritableSignal<boolean> = signal(false);
    public adminData: WritableSignal<AdminData | null> = signal(null);
    public permissions: WritableSignal<AdminPermissions | null> = signal(null);

    async login(email: string, password: string): Promise<{ success: boolean; message: string }> {
        try {
            const response = await this.fetchService.customFetch('admins/login', {
                email,
                password
            }, 'POST');

            const data = await response.json();

            if (data.success) {
                // Fetch admin data after successful login
                await this.fetchAdminData();
            }

            return {
                success: data.success,
                message: data.message
            };
        } catch (error) {
            return {
                success: false,
                message: 'Failed to login: ' + error
            };
        }
    }

    async logout(): Promise<void> {
        try {
            await this.fetchService.customFetch('admins/logout');
            this.isLoggedIn.set(false);
            this.adminData.set(null);
            this.permissions.set(null);
        } catch (error) {
            console.error('Logout error:', error);
        }
    }

    async fetchAdminData(): Promise<boolean> {
        try {
            const response = await this.fetchService.customFetch('admins/me');
            const data = await response.json();
            // console.log('Admin data fetched:', data);
            if (data.success && data.data) {
                this.adminData.set(data.data);
                this.permissions.set(data.data.permissionSummary);
                this.isLoggedIn.set(true);
                return true;
            } else {
                this.isLoggedIn.set(false);
                return false;
            }
        } catch (error) {
            console.error('Failed to fetch admin data:', error);
            this.isLoggedIn.set(false);
            return false;
        }
    }

    hasPermission(permissionPath: string): boolean {
        const perms = this.permissions();
        if (!perms) return false;

        const parts = permissionPath.split('.');
        let current: any = perms;

        for (const part of parts) {
            if (current[part] === undefined) return false;
            current = current[part];
        }

        return current === true;
    }
}
