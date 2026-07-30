import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-ai-studio',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h1>AI Studio</h1>
    <p class="muted">Spring AI document generation via xAI (Grok). Drafts require acceptance.</p>
    <p class="muted">Tokens used this month: {{ usage() ?? '—' }}</p>
    <mat-card>
      <mat-card-content>
        <form [formGroup]="form" class="form">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Target job</mat-label>
            <mat-select formControlName="jobId">
              @for (j of jobs(); track j.id) {
                <mat-option [value]="j.id">{{ j.title }} · {{ j.company }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Instructions</mat-label>
            <textarea matInput rows="3" formControlName="instructions"></textarea>
          </mat-form-field>
          @if (message()) { <p class="msg">{{ message() }}</p> }
          <div class="actions">
            <button mat-flat-button color="primary" type="button" (click)="generate('resume')" [disabled]="!form.value.jobId">
              Tailor resume
            </button>
            <button mat-stroked-button type="button" (click)="generate('cover')" [disabled]="!form.value.jobId">
              Generate cover letter
            </button>
          </div>
        </form>
      </mat-card-content>
    </mat-card>
    <div class="docs">
      @for (doc of docs(); track doc.id) {
        <mat-card>
          <mat-card-header>
            <mat-card-title>{{ doc.type }} · v{{ doc.version }}</mat-card-title>
            <mat-card-subtitle>{{ doc.status }}</mat-card-subtitle>
          </mat-card-header>
          <mat-card-content>
            <pre>{{ doc.content }}</pre>
            @if (doc.status === 'DRAFT') {
              <button mat-flat-button color="primary" (click)="accept(doc.id)">Accept</button>
            }
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .full { width: 100%; }
      .form { display: grid; gap: 0.5rem; }
      .actions { display: flex; gap: 0.75rem; }
      .docs { display: grid; gap: 1rem; margin-top: 1rem; }
      pre { white-space: pre-wrap; background: #f8fafc; padding: 1rem; border-radius: 0.75rem; }
      .msg { color: #0f766e; }
    `,
  ],
})
export class AiStudioComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly jobs = signal<any[]>([]);
  readonly docs = signal<any[]>([]);
  readonly usage = signal<number | null>(null);
  readonly message = signal<string | null>(null);
  profile: any;

  readonly form = this.fb.nonNullable.group({
    jobId: [''],
    instructions: ['Emphasize backend architecture and leadership.'],
  });

  ngOnInit(): void {
    this.api.get<any>('/api/v1/profiles/me').subscribe({ next: (p) => (this.profile = p) });
    this.api.get<{ content: any[] }>('/api/v1/jobs?size=50').subscribe({ next: (p) => this.jobs.set(p.content || []) });
    this.reloadDocs();
    this.api.get<{ tokensUsedThisMonth: number }>('/api/v1/ai/usage').subscribe({
      next: (u) => this.usage.set(u.tokensUsedThisMonth),
    });
  }

  generate(kind: 'resume' | 'cover'): void {
    const job = this.jobs().find((j) => j.id === this.form.value.jobId);
    if (!this.profile || !job) return;
    const skills = (this.profile.skills || []).map((s: any) => s.name).join(', ');
    const payload = {
      profileId: this.profile.id,
      jobId: job.id,
      profileContext: `Headline: ${this.profile.headline || ''}\nSummary: ${this.profile.summary || ''}\nSkills: ${skills}\nResume:\n${this.profile.resumeText || ''}`,
      jobContext: `${job.title} at ${job.company}\nSkills: ${job.skillsText || ''}\n${job.description}`,
      instructions: this.form.value.instructions,
    };
    const path = kind === 'resume' ? '/api/v1/ai/resume/tailor' : '/api/v1/ai/cover-letter';
    this.api.post(path, payload).subscribe({
      next: () => {
        this.message.set(kind === 'resume' ? 'Tailored resume draft generated' : 'Cover letter draft generated');
        this.reloadDocs();
      },
      error: (e) => this.message.set(e?.error?.detail || 'Generation failed'),
    });
  }

  accept(id: string): void {
    this.api.post(`/api/v1/ai/documents/${id}/accept`, {}).subscribe({ next: () => this.reloadDocs() });
  }

  private reloadDocs(): void {
    this.api.get<any[]>('/api/v1/ai/documents').subscribe({ next: (d) => this.docs.set(d || []) });
  }
}
