import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { PrepListRow } from '../../api/prep-metadata.util';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';

@Component({
  selector: 'app-practice-prep-picker-page',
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
      title="Question practice"
      subtitle="Choose a preparation workspace to practice interview questions."
    />

    @if (loading()) {
      <mat-card appearance="outlined">
        <mat-card-content><app-ii-skeleton-loader [count]="5" /></mat-card-content>
      </mat-card>
    } @else if (error()) {
      <app-ii-error-panel title="Could not load preparations" [message]="error()!" (retry)="load()" />
    } @else if (!rows().length) {
      <app-ii-empty-state
        icon="edit_note"
        title="No preparations to practice"
        message="Create a preparation and generate questions first."
      >
        <a mat-flat-button color="primary" routerLink="/app/preparations/new">Create preparation</a>
      </app-ii-empty-state>
    } @else {
      <div class="grid">
        @for (row of rows(); track row.id) {
          <mat-card appearance="outlined" class="card">
            <mat-card-header>
              <mat-card-title>{{ row.name }}</mat-card-title>
              <mat-card-subtitle>{{ row.company }} · {{ row.role }} · {{ row.status }}</mat-card-subtitle>
            </mat-card-header>
            <mat-card-content>
              <div class="label">Readiness {{ row.readiness | number: '1.0-0' }}%</div>
              <mat-progress-bar mode="determinate" [value]="row.readiness" />
              <p class="muted">
                Updated {{ row.lastUpdated ? (row.lastUpdated | date: 'mediumDate') : '—' }}
              </p>
            </mat-card-content>
            <mat-card-actions align="end">
              <a mat-flat-button color="primary" [routerLink]="['/app/practice', row.id]">
                Practice
                <mat-icon iconPositionEnd>arrow_forward</mat-icon>
              </a>
            </mat-card-actions>
          </mat-card>
        }
      </div>
    }
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 1rem;
      }
      .label {
        font-size: 0.8rem;
        color: #64748b;
        margin-bottom: 0.35rem;
      }
      .muted {
        color: #94a3b8;
        font-size: 0.85rem;
        margin: 0.5rem 0 0;
      }
    `,
  ],
})
export class PracticePrepPickerPage implements OnInit {
  private readonly prepApi = inject(InterviewPrepApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly rows = signal<PrepListRow[]>([]);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.prepApi.listPrepRows(0, 50).subscribe({
      next: (rows) => {
        this.rows.set(rows.filter((r) => r.status !== 'ARCHIVED'));
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || err?.message || 'Failed to load preparations.');
      },
    });
  }
}
