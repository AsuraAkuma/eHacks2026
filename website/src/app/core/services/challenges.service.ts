import { Injectable, signal, WritableSignal } from "@angular/core";
import { sign } from "crypto";

export class Challenge {
    public id: number;
    public name: string;
    public description: string;
    public points: number;

    constructor(id: number, name: string, description: string, points: number) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.points = points;
    }
}
@Injectable({ providedIn: 'root' })
export class ChallengesService {
    public challengesCompleted: WritableSignal<Challenge[]> = signal([]);
    public challengesAvailable: WritableSignal<Challenge[]> = signal([]);
    public challengesUnavailable: WritableSignal<Challenge[]> = signal([]);

    getChallengesCompleted(): Challenge[] {
        return this.challengesCompleted();
    }
    setChallengesCompleted(challenges: Challenge[]): void {
        this.challengesCompleted.set(challenges);
    }
    getChallengesAvailable(): Challenge[] {
        return this.challengesAvailable();
    }
    setChallengesAvailable(challenges: Challenge[]): void {
        this.challengesAvailable.set(challenges);
    }
    getChallengesUnavailable(): Challenge[] {
        return this.challengesUnavailable();
    }
    setChallengesUnavailable(challenges: Challenge[]): void {
        this.challengesUnavailable.set(challenges);
    }
    getTotalChallengesCount(): number {
        return this.challengesAvailable().length + this.challengesCompleted().length + this.challengesUnavailable().length;
    }
}