import { Injectable, signal, WritableSignal } from "@angular/core";

class User {
    public id: number | null;
    public email: string | null;
    public checkedIn: boolean | null;
    public shirtSize: number | null;
    public firstName: string | null;
    public lastName: string | null;
    public resume: string | null;
    public school: string | null;
    public schoolYear: string | null;
    public major: string | null;
    public githubUsername: string | null;
    public needsTransport: boolean | null;
    public allergies: string | null;
    public publicList: boolean | null;
    public profilePictureUrl: string | null;
    public challengesCompleted: number[] | null;

    constructor() {
        this.id = null;
        this.email = null;
        this.checkedIn = null;
        this.shirtSize = null;
        this.firstName = null;
        this.lastName = null;
        this.resume = null;
        this.school = null;
        this.schoolYear = null;
        this.major = null;
        this.githubUsername = null;
        this.needsTransport = null;
        this.allergies = null;
        this.publicList = null;
        this.profilePictureUrl = null;
        this.challengesCompleted = null;
    }
}

@Injectable({ providedIn: 'root' })
export class UserService {
    private userData: User | null = new User();
    public firstName: WritableSignal<string | null> = signal(null);
    public lastName: WritableSignal<string | null> = signal(null);
    public email: WritableSignal<string | null> = signal(null);
    public school: WritableSignal<string | null> = signal(null);
    public major: WritableSignal<string | null> = signal(null);
    public githubUsername: WritableSignal<string | null> = signal(null);
    public schoolYear: WritableSignal<string | null> = signal(null);
    public profilePictureUrl: WritableSignal<string | null> = signal(null);
    public shirtSizeId: WritableSignal<number | null> = signal(null);
    public shirtSizeName: WritableSignal<string | null> = signal(null);
    public allergies: WritableSignal<string | null> = signal(null);
    public needsTransport: WritableSignal<boolean | null> = signal(null);
    public privacyPublicName: WritableSignal<boolean | null> = signal(null);
    public privacyPublicProfilePicture: WritableSignal<boolean | null> = signal(null);
    public altForegroundColor: WritableSignal<string | null> = signal(null);
    public altBackgroundColor: WritableSignal<string | null> = signal(null);
    setUserData(data: User): void {
        this.userData = data;
    }
    getUserData(): User | null {
        return this.userData;
    }
}