import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatButtonModule],
  template: `
    <h1>Dashboard</h1>
    <p class="muted">Pipeline health, matches, and recent activity.</p>
    <div class="grid">
      @for (stage of stages; track stage) {
        <mat-card>
          <mat-card-content>
            <div class="label">{{ stage }}</div>
            <div class="value">{{ counts()[stage] || 0 }}</div>
          </mat-card-content>
        </mat-card>
      }
    </div>
    <div class="row">
      <mat-card>
        <mat-card-header><mat-card-title>Matching</mat-card-title></mat-card-header>
        <mat-card-content>
          <p>{{ matchSummary() }}</p>
          <a mat-stroked-button routerLink="/app/jobs">Manage jobs</a>
          <a mat-flat-button color="primary" routerLink="/app/matches">Run matches</a>
        </mat-card-content>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>Notifications</mat-card-title></mat-card-header>
        <mat-card-content>
          <ul>
            @for (n of notifications(); track n.id) {
              <li [class.unread]="!n.read">{{ n.title }}</li>
            } @empty {
              <li class="muted">No notifications yet.</li>
            }
          </ul>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 1rem; margin: 1rem 0 1.5rem; }
      .label { font-size: 0.75rem; color: #64748b; text-transform: uppercase; letter-spacing: 0.06em; }
      .value { font-size: 2rem; font-weight: 700; margin-top: 0.35rem; }
      .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
      mat-card-content a { margin-right: 0.5rem; margin-top: 0.75rem; }
      .unread { font-weight: 600; }
      ul { padding-left: 1rem; }
      @media (max-width: 900px) { .grid, .row { grid-template-columns: 1fr 1fr; } }
    `,
  ],
})
export class DashboardComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly stages = ['SAVED', 'APPLIED', 'INTERVIEW', 'OFFER'];
  readonly counts = signal<Record<string, number>>({});
  readonly matchSummary = signal('No matches yet.');
  readonly notifications = signal<Array<{ id: string; title: string; read: boolean }>>([]);

  ngOnInit(): void {
    this.api.get<{ countsByStage: Record<string, number> }>('/api/v1/applications/pipeline').subscribe({
      next: (p) => this.counts.set(p.countsByStage || {}),
    });
    this.api.get<Array<{ id: string; score: number }>>('/api/v1/matches').subscribe({
      next: (m) =>
        this.matchSummary.set(
          m?.length ? `${m.length} ranked matches · top score ${m[0].score.toFixed(1)}` : 'No matches yet. Import jobs and run matching.'
        ),
      error: () => undefined,
    });
    this.api.get<Array<{ id: string; title: string; read: boolean }>>('/api/v1/notifications').subscribe({
      next: (n) => this.notifications.set((n || []).slice(0, 5)),
      error: () => undefined,
    });
  }
}
