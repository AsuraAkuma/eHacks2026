import { Injectable, signal, WritableSignal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
    public isLoggedIn: WritableSignal<boolean> = signal(false);
}
