import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Router, RouterLink } from '@angular/router';
import { InterviewMockApiService } from '../../api/interview-mock-api.service';
import { PrepMockStats } from '../../api/mock-workspace.util';
import { MockSessionResponse } from '../../api/models/interview-intelligence.models';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';
import { CreateMockDialogComponent } from './create-mock-dialog.component';

@Component({
  selector: 'app-mock-dashboard-page',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressBarModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
  ],
  template: `
    <app-ii-page-title
      title="Mock interview"
      subtitle="Timed sessions with scored answers against your preparation workspaces."
    >
      <a mat-stroked-button routerLink="/app/mock/history">
        <mat-icon>history</mat-icon>
        History
      </a>
      <button mat-flat-button color="primary" type="button" (click)="openCreate()">
        <mat-icon>play_arrow</mat-icon>
        New session
      </button>
    </app-ii-page-title>

    @if (loading()) {
      <app-ii-skeleton-loader [count]="6" />
    } @else if (error()) {
      <app-ii-error-panel title="Could not load mock dashboard" [message]="error()!" (retry)="load()" />
    } @else {
      <section class="section">
        <h2>Preparation workspaces</h2>
        @if (!prepStats().length) {
          <app-ii-empty-state
            icon="folder_special"
            title="No preparations available"
            message="Create a preparation workspace with questions before starting a mock."
          >
            <a mat-flat-button color="primary" routerLink="/app/preparations/new">Create preparation</a>
          </app-ii-empty-state>
        } @else {
          <div class="grid">
            @for (row of prepStats(); track row.prep.id) {
              <mat-card appearance="outlined">
                <mat-card-header>
                  <mat-card-title>{{ row.prep.name }}</mat-card-title>
                  <mat-card-subtitle>
                    {{ row.prep.company }} · {{ row.prep.role }} · {{ row.prep.status }}
                  </mat-card-subtitle>
                </mat-card-header>
                <mat-card-content>
                  <div class="kv">
                    <div><span class="k">Sessions</span><span>{{ row.sessionCount }}</span></div>
                    <div>
                      <span class="k">Best score</span>
                      <span>{{ row.bestScore === null ? '—' : (row.bestScore | number: '1.0-0') }}</span>
                    </div>
                    <div>
                      <span class="k">Last attempt</span>
                      <span>{{ row.lastAttempt ? (row.lastAttempt | date: 'mediumDate') : '—' }}</span>
                    </div>
                    <div>
                      <span class="k">Last status</span>
                      <span class="chip">{{ row.lastStatus || '—' }}</span>
                    </div>
                  </div>
                  <mat-progress-bar mode="determinate" [value]="row.bestScore ?? 0" />
                </mat-card-content>
                <mat-card-actions align="end">
                  @if (row.lastSessionId && isResumable(row.lastStatus)) {
                    <a mat-button [routerLink]="['/app/mock/session', row.lastSessionId]">Resume</a>
                  }
                  <button mat-flat-button color="primary" type="button" (click)="openCreate(row.prep.id)">
                    Start mock
                  </button>
                </mat-card-actions>
              </mat-card>
            }
          </div>
        }
      </section>

      <section class="section">
        <div class="head">
          <h2>Previous mock sessions</h2>
          <a mat-button routerLink="/app/mock/history">View all</a>
        </div>
        @if (!recent().length) {
          <p class="muted">No mock sessions yet.</p>
        } @else {
          <div class="list">
            @for (s of recent(); track s.id) {
              <mat-card appearance="outlined" class="row-card">
                <mat-card-content class="row">
                  <div>
                    <div class="title">{{ s.mode || 'Mock' }} · {{ s.status }}</div>
                    <div class="muted">
                      {{ (s.completedAt || s.createdAt) ? ((s.completedAt || s.createdAt)! | date: 'medium') : '—' }}
                      · Q {{ s.answeredCount || 0 }}/{{ s.questionCount || 0 }}
                    </div>
                  </div>
                  <div class="score">
                    {{ displayScore(s) === null ? '—' : (displayScore(s)! | number: '1.0-0') }}
                  </div>
                  <a mat-stroked-button [routerLink]="['/app/mock/session', s.id]">Open</a>
                </mat-card-content>
              </mat-card>
            }
          </div>
        }
      </section>
    }
  `,
  styles: [
    `
      .section {
        margin-bottom: 1.5rem;
      }
      h2 {
        margin: 0 0 0.75rem;
        font-size: 1.1rem;
      }
      .head {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 0.5rem;
      }
      .grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 1rem;
      }
      .kv {
        display: grid;
        gap: 0.4rem;
        margin-bottom: 0.75rem;
        font-size: 0.9rem;
      }
      .kv > div {
        display: flex;
        justify-content: space-between;
        gap: 0.5rem;
      }
      .k {
        color: #64748b;
      }
      .chip {
        font-size: 0.75rem;
        font-weight: 700;
        padding: 0.1rem 0.45rem;
        border-radius: 999px;
        background: #e0e7ff;
        color: #3730a3;
      }
      .list {
        display: grid;
        gap: 0.5rem;
      }
      .row {
        display: flex;
        align-items: center;
        gap: 1rem;
      }
      .row .title {
        font-weight: 600;
      }
      .score {
        margin-left: auto;
        font-size: 1.25rem;
        font-weight: 800;
      }
      .muted {
        color: #94a3b8;
        font-size: 0.85rem;
      }
      @media (max-width: 700px) {
        .row {
          flex-wrap: wrap;
        }
        .score {
          margin-left: 0;
        }
      }
    `,
  ],
})
export class MockDashboardPage implements OnInit {
  private readonly mockApi = inject(InterviewMockApiService);
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly prepStats = signal<PrepMockStats[]>([]);
  readonly recent = signal<MockSessionResponse[]>([]);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.mockApi.loadDashboard().subscribe({
      next: (data) => {
        this.prepStats.set(data.prepStats);
        this.recent.set(data.recentSessions);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || err?.message || 'Failed to load dashboard.');
      },
    });
  }

  openCreate(prepId?: string): void {
    const ref = this.dialog.open(CreateMockDialogComponent, {
      width: '520px',
      maxWidth: '95vw',
      data: prepId ? { prepId } : null,
      autoFocus: 'dialog',
    });
    ref.afterClosed().subscribe((session) => {
      if (session?.id) {
        this.router.navigate(['/app/mock/session', session.id]);
      } else {
        this.load();
      }
    });
  }

  isResumable(status: string | null): boolean {
    return status === 'READY' || status === 'IN_PROGRESS' || status === 'PAUSED' || status === 'CREATED';
  }

  displayScore(s: MockSessionResponse): number | null {
    return s.overallScore ?? s.summary?.averageScore ?? null;
  }
}
