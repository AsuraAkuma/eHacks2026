import { Routes } from '@angular/router';
import { RegisterComponent } from './register';
import { HomeComponent } from './home';
import { LoginComponent } from './login';
import { SponsorsComponent } from './sponsors';
import { TeamsComponent } from './teams';
import { AdminLoginComponent } from './admin/login';
import { DashboardComponent } from './dashboard';
import { ResetPasswordComponent } from './resetPassword';
import { JoinTeamComponent } from './joinTeam';
import { AdminDashboardComponent } from './admin/dashboard';
import { AdminResumeViewerComponent } from './admin/resume-viewer';
import { JudgeLoginComponent } from './judge-login';
import { JudgePortalComponent } from './judge-portal';



export const routes: Routes = [
    { path: '', component: HomeComponent },
    { path: 'index', redirectTo: '', pathMatch: 'full' },
    { path: 'register', component: RegisterComponent },
    { path: 'login', component: LoginComponent },
    { path: 'resetPassword', component: ResetPasswordComponent },
    { path: 'sponsors', component: SponsorsComponent },
    { path: 'teams', component: TeamsComponent },
    { path: 'admin/login', component: AdminLoginComponent },
    { path: 'admin/dashboard', component: AdminDashboardComponent },
    { path: 'admin/resumes/:userId', component: AdminResumeViewerComponent },
    { path: 'judge/login', component: JudgeLoginComponent },
    { path: 'judge/portal', component: JudgePortalComponent },
    { path: 'dashboard', component: DashboardComponent },
    { path: 'joinTeam/:inviteCode', component: JoinTeamComponent },
    { path: 'assets/:path', redirectTo: '/assets/:path', pathMatch: 'full' },
    // Wildcard route for a 404 page can be added here, keep it last
    { path: '**', redirectTo: '' }
];

