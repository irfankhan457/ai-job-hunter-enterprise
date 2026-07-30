import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h1>Candidate profile</h1>
    <p class="muted">Used by matching and Spring AI document generation.</p>
    <mat-card>
      <mat-card-content>
        <form [formGroup]="form" class="grid" (ngSubmit)="save()">
          <mat-form-field appearance="outline"><mat-label>Headline</mat-label><input matInput formControlName="headline" /></mat-form-field>
          <mat-form-field appearance="outline" class="span2"><mat-label>Summary</mat-label><textarea matInput rows="4" formControlName="summary"></textarea></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Location</mat-label><input matInput formControlName="location" /></mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Remote</mat-label>
            <mat-select formControlName="remotePreference">
              @for (v of remoteOptions; track v) { <mat-option [value]="v">{{ v }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Seniority</mat-label>
            <mat-select formControlName="seniority">
              @for (v of seniorityOptions; track v) { <mat-option [value]="v">{{ v }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Skills (comma-separated)</mat-label><input matInput formControlName="skillsCsv" /></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Salary min</mat-label><input matInput formControlName="desiredSalaryMin" /></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Salary max</mat-label><input matInput formControlName="desiredSalaryMax" /></mat-form-field>
          <mat-form-field appearance="outline" class="span2"><mat-label>Resume text</mat-label><textarea matInput rows="6" formControlName="resumeText"></textarea></mat-form-field>
          @if (message()) { <p class="msg">{{ message() }}</p> }
          <div class="actions span2">
            <button mat-flat-button color="primary" type="submit">Save profile</button>
            <button mat-stroked-button type="button" (click)="extractSkills()">Extract skills with AI</button>
          </div>
        </form>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0.5rem 1rem; }
      .span2 { grid-column: span 2; }
      .actions { display: flex; gap: 0.75rem; margin-top: 0.5rem; }
      .msg { color: #0f766e; }
    `,
  ],
})
export class ProfileComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly message = signal<string | null>(null);
  readonly remoteOptions = ['ANY', 'REMOTE', 'HYBRID', 'ONSITE'];
  readonly seniorityOptions = ['INTERN', 'JUNIOR', 'MID', 'SENIOR', 'LEAD', 'PRINCIPAL', 'EXECUTIVE'];
  profileId = '';

  readonly form = this.fb.nonNullable.group({
    headline: [''],
    summary: [''],
    location: [''],
    remotePreference: ['ANY', Validators.required],
    seniority: ['MID', Validators.required],
    skillsCsv: [''],
    desiredSalaryMin: [''],
    desiredSalaryMax: [''],
    resumeText: [''],
  });

  ngOnInit(): void {
    this.api.get<any>('/api/v1/profiles/me').subscribe({
      next: (p) => {
        this.profileId = p.id;
        this.form.patchValue({
          headline: p.headline || '',
          summary: p.summary || '',
          location: p.location || '',
          remotePreference: p.remotePreference || 'ANY',
          seniority: p.seniority || 'MID',
          skillsCsv: (p.skills || []).map((s: any) => s.name).join(', '),
          desiredSalaryMin: p.desiredSalaryMin?.toString() || '',
          desiredSalaryMax: p.desiredSalaryMax?.toString() || '',
          resumeText: p.resumeText || '',
        });
      },
    });
  }

  save(): void {
    const v = this.form.getRawValue();
    this.api
      .put('/api/v1/profiles/me', {
        headline: v.headline,
        summary: v.summary,
        location: v.location,
        remotePreference: v.remotePreference,
        seniority: v.seniority,
        desiredSalaryMin: v.desiredSalaryMin ? Number(v.desiredSalaryMin) : null,
        desiredSalaryMax: v.desiredSalaryMax ? Number(v.desiredSalaryMax) : null,
        salaryCurrency: 'USD',
        resumeText: v.resumeText,
        skills: v.skillsCsv
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean)
          .map((name) => ({ name, proficiency: 'ADVANCED' })),
        experiences: [],
        educations: [],
      })
      .subscribe({
        next: () => this.message.set('Profile saved'),
        error: (e) => this.message.set(e?.error?.detail || 'Save failed'),
      });
  }

  extractSkills(): void {
    const text = this.form.value.resumeText || this.form.value.summary || '';
    this.api.post<{ skills: string[] }>('/api/v1/profiles/me/extract-skills', { text }).subscribe({
      next: (res) => {
        const current = (this.form.value.skillsCsv || '')
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean);
        this.form.patchValue({ skillsCsv: Array.from(new Set([...current, ...res.skills])).join(', ') });
        this.message.set('Skills extracted');
      },
      error: (e) => this.message.set(e?.error?.detail || 'Extraction failed'),
    });
  }
}
