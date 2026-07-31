import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet, Router } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <mat-sidenav-container class="shell">
      <mat-sidenav mode="side" opened class="nav">
        <div class="brand">
          <div class="eyebrow">AI Job Hunter</div>
          <div class="title">Enterprise</div>
          <div class="org">{{ auth.user?.organizationName }}</div>
          <div class="email">{{ auth.user?.email }}</div>
        </div>
        <mat-nav-list>
          @for (item of nav; track item.path) {
            <a mat-list-item [routerLink]="item.path" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: item.exact === true }">
              {{ item.label }}
            </a>
          }
        </mat-nav-list>
        <button mat-stroked-button class="logout" (click)="logout()">Sign out</button>
      </mat-sidenav>
      <mat-sidenav-content class="content">
        <router-outlet />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [
    `
      .shell { min-height: 100vh; }
      .nav { width: 260px; padding: 1rem; background: #0f172a; color: #fff; }
      .brand { margin-bottom: 1.5rem; }
      .eyebrow { font-size: 0.75rem; letter-spacing: 0.12em; text-transform: uppercase; color: #7dd3fc; }
      .title { font-size: 1.25rem; font-weight: 700; margin-top: 0.25rem; }
      .org { margin-top: 1rem; font-weight: 600; }
      .email { font-size: 0.85rem; color: #94a3b8; }
      a.active { background: rgba(37, 99, 235, 0.35) !important; border-radius: 0.75rem; }
      .logout { width: 100%; margin-top: 1.5rem; color: #e2e8f0; border-color: #334155; }
      .content { padding: 1.5rem; background: #f8fafc; min-height: 100vh; }
      ::ng-deep .nav .mat-mdc-list-item { color: #e2e8f0; }
    `,
  ],
})
export class ShellComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly nav = [
    { path: '/app', label: 'Dashboard', exact: true },
    { path: '/app/profile', label: 'Profile' },
    { path: '/app/jobs', label: 'Jobs' },
    { path: '/app/matches', label: 'Matches' },
    { path: '/app/applications', label: 'Applications' },
    { path: '/app/interview', label: 'Interview Intelligence' },
    { path: '/app/ai', label: 'AI Studio' },
    { path: '/app/settings', label: 'Settings' },
  ];

  logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}
