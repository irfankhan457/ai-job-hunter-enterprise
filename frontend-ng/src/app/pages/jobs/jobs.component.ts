import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-jobs',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatCheckboxModule, MatButtonModule],
  template: `
    <h1>Jobs</h1>
    <p class="muted">Browse and import tenant job postings.</p>
    <mat-form-field appearance="outline" class="full">
      <mat-label>Search</mat-label>
      <input matInput [value]="q()" (input)="onSearch($event)" />
    </mat-form-field>
    <div class="row">
      <mat-card>
        <mat-card-header><mat-card-title>Create job</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="create()">
            <mat-form-field appearance="outline" class="full"><mat-label>Title</mat-label><input matInput formControlName="title" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Company</mat-label><input matInput formControlName="company" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Location</mat-label><input matInput formControlName="location" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Skills</mat-label><input matInput formControlName="skillsText" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Description</mat-label><textarea matInput rows="4" formControlName="description"></textarea></mat-form-field>
            <mat-checkbox formControlName="remoteAllowed">Remote allowed</mat-checkbox>
            <div class="actions"><button mat-flat-button color="primary" type="submit">Create job</button></div>
          </form>
        </mat-card-content>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>Import JSON</mat-card-title></mat-card-header>
        <mat-card-content>
          <mat-form-field appearance="outline" class="full">
            <mat-label>JSON payload</mat-label>
            <textarea matInput rows="14" [value]="importJson()" (input)="importJson.set($any($event.target).value)"></textarea>
          </mat-form-field>
          <button mat-stroked-button (click)="importJobs()">Import jobs</button>
        </mat-card-content>
      </mat-card>
    </div>
    @if (message()) { <p class="msg">{{ message() }}</p> }
    <div class="list">
      @for (job of jobs(); track job.id) {
        <mat-card>
          <mat-card-content>
            <h3>{{ job.title }}</h3>
            <p class="muted">{{ job.company }} @if (job.location) { · {{ job.location }} } @if (job.remoteAllowed) { · Remote }</p>
            <p>{{ job.description }}</p>
          </mat-card-content>
        </mat-card>
      } @empty {
        <p class="muted">No jobs yet.</p>
      }
    </div>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .full { width: 100%; }
      .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin: 1rem 0; }
      .actions { margin-top: 0.75rem; }
      .list { display: grid; gap: 0.75rem; }
      .msg { color: #0f766e; }
      @media (max-width: 900px) { .row { grid-template-columns: 1fr; } }
    `,
  ],
})
export class JobsComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly q = signal('');
  readonly jobs = signal<any[]>([]);
  readonly message = signal<string | null>(null);
  readonly importJson = signal(
    JSON.stringify(
      {
        jobs: [
          {
            title: 'Senior Java Engineer',
            company: 'Example Corp',
            location: 'Remote',
            remote: true,
            description: 'Build Spring Boot services with PostgreSQL and Kafka.',
            skills: 'Java, Spring Boot, PostgreSQL, Kafka',
          },
        ],
      },
      null,
      2
    )
  );

  readonly form = this.fb.nonNullable.group({
    title: ['', Validators.required],
    company: ['', Validators.required],
    location: [''],
    skillsText: [''],
    description: ['', Validators.required],
    remoteAllowed: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  onSearch(event: Event): void {
    this.q.set((event.target as HTMLInputElement).value);
    this.load();
  }

  load(): void {
    const query = this.q() ? `?q=${encodeURIComponent(this.q())}&size=50` : '?size=50';
    this.api.get<{ content: any[] }>(`/api/v1/jobs${query}`).subscribe({
      next: (page) => this.jobs.set(page.content || []),
    });
  }

  create(): void {
    if (this.form.invalid) return;
    this.api
      .post('/api/v1/jobs', {
        ...this.form.getRawValue(),
        employmentType: 'FULL_TIME',
        seniority: 'SENIOR',
      })
      .subscribe({
        next: () => {
          this.message.set('Job created');
          this.form.reset({ remoteAllowed: true });
          this.load();
        },
        error: (e) => this.message.set(e?.error?.detail || 'Create failed'),
      });
  }

  importJobs(): void {
    this.api
      .post<{ created: number; updated: number; skipped: number }>('/api/v1/jobs/import', {
        format: 'json',
        content: this.importJson(),
      })
      .subscribe({
        next: (r) => {
          this.message.set(`Import: ${r.created} created, ${r.updated} updated, ${r.skipped} skipped`);
          this.load();
        },
        error: (e) => this.message.set(e?.error?.detail || 'Import failed'),
      });
  }
}
