import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ToastService } from '../../../../core/toast.service';
import { InterviewMockApiService } from '../../api/interview-mock-api.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { InterviewQuestionsApiService } from '../../api/interview-questions-api.service';
import {
  CreateMockSessionRequest,
  MockSessionResponse,
} from '../../api/models/interview-intelligence.models';
import { PrepListRow } from '../../api/prep-metadata.util';
import { defaultQuestionCount, defaultTimeLimit } from '../../api/mock-workspace.util';

export interface CreateMockDialogData {
  prepId?: string;
}

@Component({
  selector: 'app-create-mock-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <h2 mat-dialog-title>Create mock session</h2>
    <mat-dialog-content>
      @if (loading()) {
        <div class="center"><mat-spinner diameter="36" /></div>
      } @else {
        <form [formGroup]="form" class="form">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Preparation workspace</mat-label>
            <mat-select formControlName="prepId">
              @for (p of preps(); track p.id) {
                <mat-option [value]="p.id">{{ p.name }}</mat-option>
              }
            </mat-select>
            @if (form.controls.prepId.invalid && form.controls.prepId.touched) {
              <mat-error>Preparation is required</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Mode</mat-label>
            <mat-select formControlName="mode" (selectionChange)="onModeChange()">
              <mat-option value="QUICK">QUICK — short set</mat-option>
              <mat-option value="STANDARD">STANDARD — balanced</mat-option>
              <mat-option value="DEEP">DEEP — thorough</mat-option>
            </mat-select>
          </mat-form-field>

          <div class="row">
            <mat-form-field appearance="outline">
              <mat-label>Question count</mat-label>
              <input matInput type="number" min="1" max="30" formControlName="questionCount" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Time limit (sec / question)</mat-label>
              <input matInput type="number" min="30" max="600" formControlName="timeLimitSec" />
            </mat-form-field>
          </div>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Difficulties</mat-label>
            <mat-select formControlName="difficulties" multiple>
              @for (d of difficulties(); track d) {
                <mat-option [value]="d">{{ d }}</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Technologies</mat-label>
            <mat-select formControlName="technologies" multiple>
              @for (t of technologies(); track t) {
                <mat-option [value]="t">{{ t }}</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-checkbox formControlName="enrichQuestions">AI enrichment for questions</mat-checkbox>
        </form>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" [mat-dialog-close]="null" [disabled]="submitting()">Cancel</button>
      <button
        mat-flat-button
        color="primary"
        type="button"
        (click)="submit()"
        [disabled]="form.invalid || submitting() || loading()"
      >
        {{ submitting() ? 'Creating…' : 'Create & start' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .form {
        display: flex;
        flex-direction: column;
        gap: 0.35rem;
        min-width: min(100%, 440px);
      }
      .full {
        width: 100%;
      }
      .row {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 0.75rem;
      }
      .center {
        display: flex;
        justify-content: center;
        padding: 1.5rem;
      }
      @media (max-width: 600px) {
        .row {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class CreateMockDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly mockApi = inject(InterviewMockApiService);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly questionsApi = inject(InterviewQuestionsApiService);
  private readonly toast = inject(ToastService);
  private readonly dialogRef = inject(
    MatDialogRef<CreateMockDialogComponent, MockSessionResponse | null>
  );
  readonly data = inject<CreateMockDialogData | null>(MAT_DIALOG_DATA, { optional: true });

  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly preps = signal<PrepListRow[]>([]);
  readonly difficulties = signal<string[]>(['EASY', 'MEDIUM', 'HARD']);
  readonly technologies = signal<string[]>([]);

  readonly form = this.fb.nonNullable.group({
    prepId: ['', Validators.required],
    mode: ['STANDARD' as 'QUICK' | 'STANDARD' | 'DEEP', Validators.required],
    questionCount: [10, [Validators.required, Validators.min(1), Validators.max(30)]],
    timeLimitSec: [120, [Validators.required, Validators.min(30), Validators.max(600)]],
    difficulties: [[] as string[]],
    technologies: [[] as string[]],
    enrichQuestions: [false],
  });

  ngOnInit(): void {
    this.prepApi.listPrepRows(0, 50).subscribe({
      next: (rows) => {
        const active = rows.filter((r) => r.status !== 'ARCHIVED');
        this.preps.set(active);
        const preferred = this.data?.prepId;
        if (preferred && active.some((a) => a.id === preferred)) {
          this.form.patchValue({ prepId: preferred });
        } else if (active[0]) {
          this.form.patchValue({ prepId: active[0].id });
        }
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.toast.error('Could not load preparations.');
      },
    });
    this.questionsApi.listDifficulties().subscribe({
      next: (d) => {
        if (d?.length) {
          this.difficulties.set(d);
        }
      },
    });
    this.questionsApi.listTechnologies().subscribe({
      next: (t) => this.technologies.set(t || []),
    });
  }

  onModeChange(): void {
    const mode = this.form.controls.mode.value;
    this.form.patchValue({
      questionCount: defaultQuestionCount(mode),
      timeLimitSec: defaultTimeLimit(mode),
    });
  }

  submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: CreateMockSessionRequest = {
      prepId: v.prepId,
      mode: v.mode,
      questionCount: v.questionCount,
      timeLimitSec: v.timeLimitSec,
      difficulties: v.difficulties?.length ? v.difficulties : null,
      technologies: v.technologies?.length ? v.technologies : null,
      enrichQuestions: v.enrichQuestions,
    };
    this.submitting.set(true);
    this.mockApi.createSession(body).subscribe({
      next: (created) => {
        // Auto-start so runner is immediately usable
        this.mockApi.start(created.id).subscribe({
          next: (started) => {
            this.submitting.set(false);
            this.toast.success('Mock session started.');
            this.dialogRef.close(started);
          },
          error: () => {
            this.submitting.set(false);
            this.toast.success('Session created. Start from the session screen.');
            this.dialogRef.close(created);
          },
        });
      },
      error: (err) => {
        this.submitting.set(false);
        this.toast.error(err?.error?.detail || 'Failed to create mock session.');
      },
    });
  }
}
