import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { InterviewMockApiService } from '../../api/interview-mock-api.service';
import {
  MockHistoryRow,
  formatDuration,
  scoreTrend,
} from '../../api/mock-workspace.util';
import { MockSessionResponse } from '../../api/models/interview-intelligence.models';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';

@Component({
  selector: 'app-mock-history-page',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatTableModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
  ],
  template: `
    <app-ii-page-title title="Mock history" subtitle="Previous sessions, scores, and modes.">
      <a mat-stroked-button routerLink="/app/mock">Dashboard</a>
      <a mat-flat-button color="primary" routerLink="/app/mock/new">New session</a>
    </app-ii-page-title>

    @if (loading()) {
      <app-ii-skeleton-loader [count]="5" />
    } @else if (error()) {
      <app-ii-error-panel title="Could not load history" [message]="error()!" (retry)="load()" />
    } @else if (!rows().length) {
      <app-ii-empty-state
        icon="history"
        title="No mock history"
        message="Run a mock interview to see scores and trends here."
      >
        <a mat-flat-button color="primary" routerLink="/app/mock/new">Start mock</a>
      </app-ii-empty-state>
    } @else {
      @if (trend().length > 1) {
        <mat-card appearance="outlined" class="trend">
          <mat-card-header>
            <mat-card-title>Score trend</mat-card-title>
            <mat-card-subtitle>Chronological overall scores</mat-card-subtitle>
          </mat-card-header>
          <mat-card-content>
            <div class="bars">
              @for (p of trend(); track p.id) {
                <div class="bar-col" [title]="p.score + ' @ ' + p.at">
                  <div class="bar" [style.height.%]="p.score"></div>
                  <div class="bar-label">{{ p.score | number: '1.0-0' }}</div>
                </div>
              }
            </div>
          </mat-card-content>
        </mat-card>
      }

      <mat-card appearance="outlined" class="filters">
        <mat-card-content class="filters-row">
          <mat-form-field appearance="outline" class="grow">
            <mat-label>Search</mat-label>
            <input matInput [formControl]="searchCtrl" placeholder="Prep, mode, status…" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Mode</mat-label>
            <mat-select [formControl]="modeCtrl">
              <mat-option value="">All</mat-option>
              <mat-option value="QUICK">QUICK</mat-option>
              <mat-option value="STANDARD">STANDARD</mat-option>
              <mat-option value="DEEP">DEEP</mat-option>
            </mat-select>
          </mat-form-field>
        </mat-card-content>
      </mat-card>

      <div class="table-wrap">
        <table mat-table [dataSource]="filtered()" class="table">
          <ng-container matColumnDef="prep">
            <th mat-header-cell *matHeaderCellDef>Preparation</th>
            <td mat-cell *matCellDef="let r">{{ r.prepLabel }}</td>
          </ng-container>
          <ng-container matColumnDef="mode">
            <th mat-header-cell *matHeaderCellDef>Mode</th>
            <td mat-cell *matCellDef="let r">{{ r.mode }}</td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let r">{{ r.status }}</td>
          </ng-container>
          <ng-container matColumnDef="score">
            <th mat-header-cell *matHeaderCellDef>Score</th>
            <td mat-cell *matCellDef="let r">
              {{ r.overallScore === null ? '—' : (r.overallScore | number: '1.0-0') }}
            </td>
          </ng-container>
          <ng-container matColumnDef="time">
            <th mat-header-cell *matHeaderCellDef>Duration</th>
            <td mat-cell *matCellDef="let r">{{ formatDuration(r.totalTimeSec) }}</td>
          </ng-container>
          <ng-container matColumnDef="when">
            <th mat-header-cell *matHeaderCellDef>Completed</th>
            <td mat-cell *matCellDef="let r">
              {{ (r.completedAt || r.createdAt) ? ((r.completedAt || r.createdAt)! | date: 'medium') : '—' }}
            </td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef></th>
            <td mat-cell *matCellDef="let r">
              <a mat-button color="primary" [routerLink]="['/app/mock/session', r.id]">Open</a>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols"></tr>
        </table>
      </div>
    }
  `,
  styles: [
    `
      .trend {
        margin-bottom: 1rem;
      }
      .bars {
        display: flex;
        align-items: flex-end;
        gap: 0.5rem;
        height: 120px;
        padding-top: 0.5rem;
      }
      .bar-col {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        height: 100%;
        justify-content: flex-end;
      }
      .bar {
        width: 100%;
        max-width: 36px;
        background: #3b82f6;
        border-radius: 6px 6px 0 0;
        min-height: 4px;
      }
      .bar-label {
        font-size: 0.7rem;
        margin-top: 0.25rem;
        color: #64748b;
      }
      .filters {
        margin-bottom: 0.75rem;
      }
      .filters-row {
        display: flex;
        flex-wrap: wrap;
        gap: 0.75rem;
      }
      .grow {
        flex: 1 1 220px;
      }
      .table-wrap {
        overflow: auto;
        background: #fff;
        border: 1px solid #e2e8f0;
        border-radius: 12px;
      }
      .table {
        width: 100%;
      }
    `,
  ],
})
export class MockHistoryPage implements OnInit {
  private readonly mockApi = inject(InterviewMockApiService);

  readonly cols = ['prep', 'mode', 'status', 'score', 'time', 'when', 'actions'];
  readonly formatDuration = formatDuration;

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly rows = signal<MockHistoryRow[]>([]);
  readonly sessions = signal<MockSessionResponse[]>([]);
  readonly searchCtrl = new FormControl('', { nonNullable: true });
  readonly modeCtrl = new FormControl('', { nonNullable: true });
  readonly search = signal('');
  readonly mode = signal('');

  readonly filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    const mode = this.mode();
    return this.rows().filter((r) => {
      if (mode && r.mode !== mode) {
        return false;
      }
      if (!q) {
        return true;
      }
      return (
        r.prepLabel.toLowerCase().includes(q) ||
        r.mode.toLowerCase().includes(q) ||
        r.status.toLowerCase().includes(q)
      );
    });
  });

  readonly trend = computed(() => scoreTrend(this.sessions()));

  constructor() {
    this.searchCtrl.valueChanges.subscribe((v) => this.search.set(v));
    this.modeCtrl.valueChanges.subscribe((v) => this.mode.set(v));
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.mockApi.loadDashboard().subscribe({
      next: (data) => {
        this.rows.set(data.historyRows);
        this.sessions.set(
          data.historyRows.map((r) => ({
            id: r.id,
            prepId: r.prepId,
            mode: r.mode,
            status: r.status,
            overallScore: r.overallScore,
            questionCount: r.questionCount,
            answeredCount: r.answeredCount,
            totalTimeSec: r.totalTimeSec,
            startedAt: r.startedAt,
            completedAt: r.completedAt,
            createdAt: r.createdAt,
            summary: r.averageScore != null ? { averageScore: r.averageScore } : null,
          }))
        );
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || 'Failed to load history.');
      },
    });
  }
}
