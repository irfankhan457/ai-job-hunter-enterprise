import { Component, OnInit, inject, signal } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ApiService } from '../../../../core/api.service';
import { ToastService } from '../../../../core/toast.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { CreatePrepRequest, PrepWorkspaceResponse } from '../../api/models/interview-intelligence.models';
import { PrepPriority, packNotes } from '../../api/prep-metadata.util';

export interface CreatePrepDialogData {
  /** Pre-selected profile id if known */
  profileId?: string;
}

interface JobOption {
  id: string;
  title: string;
  company: string;
}

@Component({
  selector: 'app-create-prep-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <h2 mat-dialog-title>Create preparation</h2>
    <mat-dialog-content>
      <p class="hint">Link a profile and job to start an interview prep workspace.</p>
      @if (loadingOptions()) {
        <div class="center"><mat-spinner diameter="36" /></div>
      } @else {
        <form [formGroup]="form" class="form" (ngSubmit)="submit()">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Profile</mat-label>
            <mat-select formControlName="profileId">
              @for (p of profiles(); track p.id) {
                <mat-option [value]="p.id">{{ p.label }}</mat-option>
              }
            </mat-select>
            @if (form.controls.profileId.invalid && form.controls.profileId.touched) {
              <mat-error>Profile is required</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Job</mat-label>
            <mat-select formControlName="jobId">
              @for (j of jobs(); track j.id) {
                <mat-option [value]="j.id">{{ j.title }} · {{ j.company }}</mat-option>
              }
            </mat-select>
            @if (form.controls.jobId.invalid && form.controls.jobId.touched) {
              <mat-error>Job is required</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Company (override)</mat-label>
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
          </div>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Expected date</mat-label>
            <input matInput type="date" formControlName="expectedDate" />
          </mat-form-field>

          <mat-form-field appearance="outline" class="full">
            <mat-label>Notes</mat-label>
            <textarea matInput rows="3" formControlName="notes" maxlength="4000"></textarea>
          </mat-form-field>
        </form>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" [mat-dialog-close]="null" [disabled]="submitting()">
        Cancel
      </button>
      <button
        mat-flat-button
        color="primary"
        type="button"
        (click)="submit()"
        [disabled]="form.invalid || submitting() || loadingOptions()"
      >
        @if (submitting()) {
          Creating…
        } @else {
          Create
        }
      </button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .hint {
        margin: 0 0 1rem;
        color: #64748b;
        font-size: 0.9rem;
      }
      .form {
        display: flex;
        flex-direction: column;
        gap: 0.25rem;
        min-width: min(100%, 420px);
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
export class CreatePrepDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly toast = inject(ToastService);
  private readonly dialogRef = inject(MatDialogRef<CreatePrepDialogComponent, PrepWorkspaceResponse | null>);
  readonly data = inject<CreatePrepDialogData | null>(MAT_DIALOG_DATA, { optional: true });

  readonly loadingOptions = signal(true);
  readonly submitting = signal(false);
  readonly profiles = signal<Array<{ id: string; label: string }>>([]);
  readonly jobs = signal<JobOption[]>([]);

  readonly form = this.fb.nonNullable.group({
    profileId: ['', Validators.required],
    jobId: ['', Validators.required],
    companyName: [''],
    interviewType: [''],
    priority: ['MEDIUM' as PrepPriority, Validators.required],
    expectedDate: [''],
    notes: [''],
  });

  ngOnInit(): void {
    this.loadOptions();
  }

  private loadOptions(): void {
    this.loadingOptions.set(true);
    this.api.get<{ id: string; headline?: string } | null>('/api/v1/profiles/me').subscribe({
      next: (p) => {
        if (p?.id) {
          this.profiles.set([{ id: p.id, label: p.headline || 'My profile' }]);
          this.form.patchValue({
            profileId: this.data?.profileId || p.id,
          });
        } else {
          this.profiles.set([]);
        }
      },
      error: () => this.profiles.set([]),
    });

    this.api.get<{ content: JobOption[] }>('/api/v1/jobs?size=50').subscribe({
      next: (page) => {
        const list = (page?.content || []).map((j) => ({
          id: j.id,
          title: j.title || 'Untitled',
          company: j.company || '—',
        }));
        this.jobs.set(list);
        this.loadingOptions.set(false);
      },
      error: () => {
        this.jobs.set([]);
        this.loadingOptions.set(false);
        this.toast.error('Could not load jobs for preparation create.');
      },
    });
  }

  submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const job = this.jobs().find((j) => j.id === v.jobId);
    let scheduledAt: string | null = null;
    if (v.expectedDate) {
      scheduledAt = new Date(`${v.expectedDate}T12:00:00.000Z`).toISOString();
    }
    const body: CreatePrepRequest = {
      profileId: v.profileId,
      jobId: v.jobId,
      companyContext: {
        name: v.companyName?.trim() || job?.company || null,
        notes: packNotes(v.priority, v.notes || ''),
      },
      interviewMeta: {
        type: v.interviewType || null,
        scheduledAt,
      },
    };
    this.submitting.set(true);
    this.prepApi.createPrep(body).subscribe({
      next: (created) => {
        this.submitting.set(false);
        this.toast.success('Preparation created.');
        this.dialogRef.close(created);
      },
      error: (err) => {
        this.submitting.set(false);
        const detail =
          err?.error?.detail ||
          err?.error?.title ||
          (err?.status === 409
            ? 'An active preparation already exists for this profile and job.'
            : 'Failed to create preparation.');
        this.toast.error(detail);
      },
    });
  }
}
