import { Injectable, signal, WritableSignal } from "@angular/core";
import { Team } from "./team.service";
export class Challenge {
    private id: number;
    private name: string;
    private description: string;
    private points: number;

    constructor() {
        this.id = 0;
        this.name = "";
        this.description = "";
        this.points = 0;
    }
}

export class TeamMember {
    public userId: number;
    public team: Team;
    public isCaptain: boolean = false;
    public isViceCaptain: boolean = false;
    public points: number = 0;
    public challenges: Challenge[] = [];
    public firstName: string = "";
    public lastName: string = "";
    public profilePictureUrl: string = "";
    public role: string = "";
    public altColorForeground: string = "";
    public altColorBackground: string = "";
    public altProfilePictureUrl: string = "";
    public altName: string = "";
    public privacyPublicName: boolean = true;
    public privacyPublicProfilePicture: boolean = true;
    public checkedIn: boolean = false;
    constructor(userId: number, team: Team, points: number, isCaptain: boolean = false, isViceCaptain: boolean = false, role: string = "", firstName: string = "", lastName: string = "", profilePictureUrl: string = "", altColorForeground: string = "", altColorBackground: string = "", altProfilePictureUrl: string = "", altName: string = "", privacyPublicName: boolean = true, privacyPublicProfilePicture: boolean = true, checkedIn: boolean = false) {
        this.userId = userId;
        this.team = team;
        this.points = points;
        this.isCaptain = isCaptain;
        this.isViceCaptain = isViceCaptain;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.profilePictureUrl = profilePictureUrl;
        this.altColorForeground = altColorForeground;
        this.altColorBackground = altColorBackground;
        this.altProfilePictureUrl = altProfilePictureUrl;
        this.altName = altName;
        this.privacyPublicName = privacyPublicName;
        this.privacyPublicProfilePicture = privacyPublicProfilePicture;
        this.checkedIn = checkedIn;
    }
}

@Injectable({ providedIn: 'root' })
export class TeamMemberService {
    private teamMemberData: TeamMember | null = new TeamMember(0, new Team(), 0, false, false, "", "", "", "");
    public isCaptain: WritableSignal<boolean> = signal(this.teamMemberData?.isCaptain || false);
    public isViceCaptain: WritableSignal<boolean> = signal(this.teamMemberData?.isViceCaptain || false);
    public points: WritableSignal<number> = signal(this.teamMemberData?.points || 0);
    setTeamMemberData(data: TeamMember): void {
        this.teamMemberData = data;
    }
    getTeamMemberData(): TeamMember | null {
        return this.teamMemberData;
    }
}