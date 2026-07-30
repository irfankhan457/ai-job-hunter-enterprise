import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { LandingComponent } from './pages/landing/landing.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { ShellComponent } from './layout/shell.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { JobsComponent } from './pages/jobs/jobs.component';
import { MatchesComponent } from './pages/matches/matches.component';
import { ApplicationsComponent } from './pages/applications/applications.component';
import { AiStudioComponent } from './pages/ai-studio/ai-studio.component';
import { SettingsComponent } from './pages/settings/settings.component';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: 'app',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', component: DashboardComponent },
      { path: 'profile', component: ProfileComponent },
      { path: 'jobs', component: JobsComponent },
      { path: 'matches', component: MatchesComponent },
      { path: 'applications', component: ApplicationsComponent },
      { path: 'ai', component: AiStudioComponent },
      { path: 'settings', component: SettingsComponent },
    ],
  },
  { path: '**', redirectTo: '' },
];
