import { DecimalPipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import {
  MockSessionResponse,
  MockSessionSummaryDto,
} from '../../api/models/interview-intelligence.models';
import { formatDuration, recommendationsFromSummary } from '../../api/mock-workspace.util';

@Component({
  selector: 'app-mock-summary',
  standalone: true,
  imports: [DecimalPipe, RouterLink, MatCardModule, MatButtonModule, MatProgressBarModule],
  template: `
    <mat-card appearance="outlined" class="hero">
      <mat-card-header>
        <mat-card-title>Session complete</mat-card-title>
        <mat-card-subtitle>
          {{ session?.mode || 'Mock' }} · {{ session?.status || 'COMPLETED' }}
        </mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <div class="score">
          {{ overall() | number: '1.0-0' }}
          <span class="unit">/ 100</span>
        </div>
        <mat-progress-bar mode="determinate" [value]="overall()" />
        <div class="meta">
          <span>{{ summary?.answeredCount ?? session?.answeredCount ?? 0 }} answered</span>
          <span>· {{ formatDuration(summary?.totalTimeSec ?? session?.totalTimeSec) }}</span>
          <span>· {{ summary?.completionPercent ?? session?.completionPercent ?? 0 }}% complete</span>
        </div>
        @if (summary?.interviewSummary) {
          <p class="blurb">{{ summary!.interviewSummary }}</p>
        }
      </mat-card-content>
    </mat-card>

    <div class="grid">
      <mat-card appearance="outlined">
        <mat-card-header><mat-card-title>Strongest topics</mat-card-title></mat-card-header>
        <mat-card-content>
          <ul>
            @for (t of summary?.strongestTopics || []; track t) {
              <li>{{ t }}</li>
            } @empty {
              <li class="muted">None listed</li>
            }
          </ul>
        </mat-card-content>
      </mat-card>
      <mat-card appearance="outlined">
        <mat-card-header><mat-card-title>Weakest topics</mat-card-title></mat-card-header>
        <mat-card-content>
          <ul>
            @for (t of summary?.weakestTopics || []; track t) {
              <li>{{ t }}</li>
            } @empty {
              <li class="muted">None listed</li>
            }
          </ul>
        </mat-card-content>
      </mat-card>
    </div>

    <mat-card appearance="outlined" class="section">
      <mat-card-header><mat-card-title>Per-question scores</mat-card-title></mat-card-header>
      <mat-card-content>
        @for (row of summary?.perQuestionScores || []; track row.mockItemId) {
          <div class="pq">
            <div class="pq-top">
              <span class="ord">#{{ row.ordinal + 1 }}</span>
              <span class="cat">{{ row.category || '—' }}</span>
              <span class="sc">{{ row.score === null || row.score === undefined ? '—' : (row.score | number: '1.0-0') }}</span>
            </div>
            <p class="snap">{{ row.questionSnapshot || 'Question' }}</p>
            <mat-progress-bar mode="determinate" [value]="row.score ?? 0" />
          </div>
        } @empty {
          <p class="muted">No per-question breakdown available.</p>
        }
      </mat-card-content>
    </mat-card>

    <mat-card appearance="outlined" class="section">
      <mat-card-header><mat-card-title>Recommendations</mat-card-title></mat-card-header>
      <mat-card-content>
        <ul>
          @for (r of recommendations(); track r) {
            <li>{{ r }}</li>
          }
        </ul>
      </mat-card-content>
      <mat-card-actions align="end">
        <a mat-stroked-button routerLink="/app/mock/history">History</a>
        <a mat-stroked-button routerLink="/app/mock">Dashboard</a>
        <button mat-flat-button color="primary" type="button" (click)="restart.emit()">
          Restart mock
        </button>
      </mat-card-actions>
    </mat-card>
  `,
  styles: [
    `
      .hero {
        margin-bottom: 1rem;
      }
      .score {
        font-size: 2.75rem;
        font-weight: 800;
        margin: 0.5rem 0;
        color: #0f172a;
      }
      .unit {
        font-size: 1rem;
        color: #64748b;
        font-weight: 600;
      }
      .meta {
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        margin-top: 0.75rem;
        color: #64748b;
        font-size: 0.9rem;
      }
      .blurb {
        margin: 0.75rem 0 0;
        line-height: 1.5;
        color: #334155;
      }
      .grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 1rem;
        margin-bottom: 1rem;
      }
      .section {
        margin-bottom: 1rem;
      }
      ul {
        margin: 0;
        padding-left: 1.1rem;
      }
      .muted {
        color: #94a3b8;
      }
      .pq {
        margin-bottom: 0.85rem;
      }
      .pq-top {
        display: flex;
        gap: 0.5rem;
        align-items: center;
        margin-bottom: 0.25rem;
      }
      .ord {
        font-weight: 700;
      }
      .cat {
        color: #64748b;
        font-size: 0.85rem;
        flex: 1;
      }
      .sc {
        font-weight: 700;
      }
      .snap {
        margin: 0 0 0.35rem;
        font-size: 0.9rem;
        color: #475569;
      }
      @media (max-width: 800px) {
        .grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class MockSummaryComponent {
  @Input() session: MockSessionResponse | null = null;
  @Input() summary: MockSessionSummaryDto | null = null;
  @Output() readonly restart = new EventEmitter<void>();

  readonly formatDuration = formatDuration;

  overall(): number {
    const v =
      this.session?.overallScore ??
      this.summary?.averageScore ??
      this.summary?.totalScore ??
      0;
    return typeof v === 'number' ? v : 0;
  }

  recommendations(): string[] {
    return recommendationsFromSummary(this.summary);
  }
}
