import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ToastService } from '../../../../core/toast.service';
import { InterviewPracticeApiService } from '../../api/interview-practice-api.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import {
  PrepWorkspaceResponse,
  ProgressSummaryResponse,
} from '../../api/models/interview-intelligence.models';
import {
  PrepPriority,
  displayName,
  toMetadataForm,
  toUpdateRequest,
} from '../../api/prep-metadata.util';
import { ConfirmDialogService } from '../../shared/confirm-dialog.service';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';

@Component({
  selector: 'app-preparation-detail-page',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatSelectModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
  ],
  template: `
    @if (loading()) {
      <app-ii-page-title title="Preparation" subtitle="Loading workspace…" />
      <mat-card appearance="outlined">
        <mat-card-content><app-ii-skeleton-loader [count]="8" /></mat-card-content>
      </mat-card>
    } @else if (error()) {
      <app-ii-page-title title="Preparation" />
      <app-ii-error-panel title="Unable to load preparation" [message]="error()!" (retry)="load()" />
      <div class="mt">
        <a mat-stroked-button routerLink="/app/preparations">Back to list</a>
      </div>
    } @else if (prep(); as p) {
      <app-ii-page-title [title]="title()" [subtitle]="'Status: ' + p.status">
        <a mat-stroked-button routerLink="/app/preparations">
          <mat-icon>arrow_back</mat-icon>
          List
        </a>
        <button mat-stroked-button color="warn" type="button" (click)="archive()">
          <mat-icon>archive</mat-icon>
          Archive
        </button>
      </app-ii-page-title>

      <div class="grid">
        <mat-card appearance="outlined">
          <mat-card-header>
            <mat-card-title>Profile & job</mat-card-title>
          </mat-card-header>
          <mat-card-content class="kv">
            <div><span class="k">Profile</span><span>{{ p.profileDisplayName || p.profileId }}</span></div>
            <div><span class="k">Role</span><span>{{ p.jobTitle || '—' }}</span></div>
            <div><span class="k">Company (job)</span><span>{{ p.jobCompany || '—' }}</span></div>
            <div><span class="k">AI status</span><span>{{ p.aiStatus || '—' }}</span></div>
            <div>
              <span class="k">Created</span>
              <span>{{ p.createdAt ? (p.createdAt | date: 'medium') : '—' }}</span>
            </div>
            <div>
              <span class="k">Updated</span>
              <span>{{ p.updatedAt ? (p.updatedAt | date: 'medium') : '—' }}</span>
            </div>
          </mat-card-content>
        </mat-card>

        <mat-card appearance="outlined">
          <mat-card-header>
            <mat-card-title>Readiness</mat-card-title>
            <mat-card-subtitle>{{ readinessScore() | number: '1.0-1' }}%</mat-card-subtitle>
          </mat-card-header>
          <mat-card-content>
            <mat-progress-bar mode="determinate" [value]="readinessScore()" />
            <p class="muted">Stored readiness score for this workspace.</p>
          </mat-card-content>
        </mat-card>
      </div>

      <mat-card appearance="outlined" class="section">
        <mat-card-header>
          <mat-card-title>Progress</mat-card-title>
          <mat-card-subtitle>Questions, practice, mocks, and learning</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          @if (progressLoading()) {
            <app-ii-skeleton-loader [count]="3" />
          } @else if (progress(); as prog) {
            <div class="progress-grid">
              <div class="metric">
                <div class="metric-label">Questions generated</div>
                <div class="metric-value">{{ prog.questionCount ?? 0 }}</div>
                <mat-progress-bar
                  mode="determinate"
                  [value]="questionBar(prog)"
                />
                <div class="metric-sub">
                  {{ prog.preparedQuestionCount ?? 0 }} marked prepared
                </div>
              </div>
              <div class="metric">
                <div class="metric-label">Practice count</div>
                <div class="metric-value">{{ practiceCount() }}</div>
                <mat-progress-bar mode="determinate" [value]="practiceBar()" />
                <div class="metric-sub">Submitted practice answers</div>
              </div>
              <div class="metric">
                <div class="metric-label">Mock sessions</div>
                <div class="metric-value">{{ prog.mockSessionCount ?? 0 }}</div>
                <mat-progress-bar mode="determinate" [value]="mockBar(prog)" />
                <div class="metric-sub">{{ prog.mocksCompleted ?? 0 }} completed</div>
              </div>
              <div class="metric">
                <div class="metric-label">Learning progress</div>
                <div class="metric-value">
                  {{ prog.learningItemsDone ?? 0 }}/{{ prog.learningItemCount ?? 0 }}
                </div>
                <mat-progress-bar mode="determinate" [value]="learningBar(prog)" />
                <div class="metric-sub">Plan items done</div>
              </div>
            </div>
          } @else {
            <app-ii-empty-state
              icon="insights"
              title="No progress data"
              message="Progress will appear as you generate questions and practice."
            />
          }
        </mat-card-content>
      </mat-card>

      <mat-card appearance="outlined" class="section">
        <mat-card-header>
          <mat-card-title>Metadata</mat-card-title>
          <mat-card-subtitle>Company, interview type, notes, priority, expected date</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="metaForm" class="meta-form" (ngSubmit)="saveMetadata()">
            <mat-form-field appearance="outline" class="full">
              <mat-label>Company</mat-label>
              <input matInput formControlName="companyName" maxlength="300" />
            </mat-form-field>
            <div class="row">
              <mat-form-field appearance="outline">
                <mat-label>Interview type</mat-label>
                <mat-select formControlName="interviewType">
                  <mat-option value="">Not set</mat-option>
                  <mat-option value="PHONE">Phone</mat-option>
                  <mat-option value="VIDEO">Video</mat-option>
                  <mat-option value="ONSITE">On-site</mat-option>
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Priority</mat-label>
                <mat-select formControlName="priority">
                  <mat-option value="LOW">Low</mat-option>
                  <mat-option value="MEDIUM">Medium</mat-option>
                  <mat-option value="HIGH">High</mat-option>
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Expected date</mat-label>
                <input matInput type="date" formControlName="expectedDate" />
              </mat-form-field>
            </div>
            <mat-form-field appearance="outline" class="full">
              <mat-label>Notes</mat-label>
              <textarea matInput rows="4" formControlName="notes" maxlength="4000"></textarea>
            </mat-form-field>
            <div class="actions">
              <button
                mat-flat-button
                color="primary"
                type="submit"
                [disabled]="metaForm.invalid || saving()"
              >
                {{ saving() ? 'Saving…' : 'Save metadata' }}
              </button>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: 1.4fr 1fr;
        gap: 1rem;
        margin-bottom: 1rem;
      }
      .section {
        margin-bottom: 1rem;
      }
      .kv {
        display: grid;
        gap: 0.65rem;
      }
      .kv > div {
        display: grid;
        grid-template-columns: 8rem 1fr;
        gap: 0.5rem;
        font-size: 0.95rem;
      }
      .k {
        color: #64748b;
        font-size: 0.8rem;
        text-transform: uppercase;
        letter-spacing: 0.04em;
      }
      .muted {
        color: #64748b;
        font-size: 0.85rem;
        margin: 0.75rem 0 0;
      }
      .progress-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 1rem;
      }
      .metric {
        background: #f8fafc;
        border-radius: 10px;
        padding: 0.85rem;
      }
      .metric-label {
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: #64748b;
      }
      .metric-value {
        font-size: 1.5rem;
        font-weight: 700;
        margin: 0.35rem 0 0.5rem;
        color: #0f172a;
      }
      .metric-sub {
        margin-top: 0.4rem;
        font-size: 0.8rem;
        color: #64748b;
      }
      .meta-form {
        display: flex;
        flex-direction: column;
        gap: 0.25rem;
        max-width: 720px;
      }
      .full {
        width: 100%;
      }
      .row {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        gap: 0.75rem;
      }
      .actions {
        margin-top: 0.5rem;
      }
      .mt {
        margin-top: 1rem;
      }
      @media (max-width: 960px) {
        .grid,
        .progress-grid,
        .row {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PreparationDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly practiceApi = inject(InterviewPracticeApiService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmDialogService);
  private readonly fb = inject(FormBuilder);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly prep = signal<PrepWorkspaceResponse | null>(null);
  readonly progress = signal<ProgressSummaryResponse | null>(null);
  readonly progressLoading = signal(true);
  readonly practiceCount = signal(0);
  readonly saving = signal(false);
  readonly title = signal('Preparation');

  readonly metaForm = this.fb.nonNullable.group({
    companyName: [''],
    interviewType: [''],
    notes: [''],
    priority: ['MEDIUM' as PrepPriority, Validators.required],
    expectedDate: [''],
  });

  private prepId = '';

  ngOnInit(): void {
    this.prepId = this.route.snapshot.paramMap.get('id') || '';
    if (!this.prepId) {
      this.error.set('Missing preparation id.');
      this.loading.set(false);
      return;
    }
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.prepApi.getPrep(this.prepId).subscribe({
      next: (p) => {
        this.prep.set(p);
        this.title.set(displayName(p));
        const form = toMetadataForm(p);
        this.metaForm.patchValue(form);
        this.loading.set(false);
        this.loadProgress();
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || err?.message || 'Preparation not found.');
      },
    });
  }

  private loadProgress(): void {
    this.progressLoading.set(true);
    forkJoin({
      progress: this.prepApi.getProgress(this.prepId).pipe(catchError(() => of(null))),
      practice: this.practiceApi.listByPrep(this.prepId).pipe(catchError(() => of([]))),
    }).subscribe({
      next: ({ progress, practice }) => {
        this.progress.set(progress);
        this.practiceCount.set(practice?.length ?? 0);
        this.progressLoading.set(false);
      },
      error: () => {
        this.progressLoading.set(false);
      },
    });
  }

  readinessScore(): number {
    const p = this.prep();
    return typeof p?.readinessScore === 'number' ? p.readinessScore : 0;
  }

  questionBar(prog: ProgressSummaryResponse): number {
    const q = prog.questionCount ?? 0;
    if (q <= 0) {
      return 0;
    }
    return Math.min(100, (q / 20) * 100);
  }

  practiceBar(): number {
    const n = this.practiceCount();
    return Math.min(100, n * 10);
  }

  mockBar(prog: ProgressSummaryResponse): number {
    const total = prog.mockSessionCount ?? 0;
    const done = prog.mocksCompleted ?? 0;
    if (total <= 0) {
      return 0;
    }
    return Math.round((done / total) * 100);
  }

  learningBar(prog: ProgressSummaryResponse): number {
    const total = prog.learningItemCount ?? 0;
    const done = prog.learningItemsDone ?? 0;
    if (total <= 0) {
      return 0;
    }
    return Math.round((done / total) * 100);
  }

  saveMetadata(): void {
    if (this.metaForm.invalid || this.saving()) {
      this.metaForm.markAllAsTouched();
      return;
    }
    const body = toUpdateRequest(this.metaForm.getRawValue());
    this.saving.set(true);
    this.prepApi.updateMetadata(this.prepId, body).subscribe({
      next: (updated) => {
        this.saving.set(false);
        this.prep.set(updated);
        this.title.set(displayName(updated));
        this.metaForm.patchValue(toMetadataForm(updated));
        this.toast.success('Metadata updated.');
      },
      error: (err) => {
        this.saving.set(false);
        this.toast.error(err?.error?.detail || 'Failed to update metadata.');
      },
    });
  }

  archive(): void {
    const name = this.title();
    this.confirm
      .open({
        title: 'Archive preparation?',
        message: `Archive “${name}”? This soft-deletes the workspace.`,
        confirmLabel: 'Archive',
        danger: true,
      })
      .subscribe((ok) => {
        if (!ok) {
          return;
        }
        this.prepApi.archivePrep(this.prepId).subscribe({
          next: () => {
            this.toast.success('Preparation archived.');
            this.router.navigate(['/app/preparations']);
          },
          error: (err) => this.toast.error(err?.error?.detail || 'Archive failed.'),
        });
      });
  }
}
