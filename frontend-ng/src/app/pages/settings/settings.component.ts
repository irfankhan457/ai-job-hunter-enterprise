import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, DecimalPipe],
  template: `
    <h1>Settings</h1>
    <p class="muted">{{ auth.user?.organizationName }} · {{ subscription()?.planName || auth.user?.planCode }}</p>
    <div class="row">
      <mat-card>
        <mat-card-header><mat-card-title>Subscription</mat-card-title></mat-card-header>
        <mat-card-content>
          @if (subscription(); as sub) {
            <p>{{ sub.planName }} ({{ sub.status }})</p>
            <p>Members limit: {{ sub.maxMembers }}</p>
            <p>AI tokens / month: {{ sub.monthlyAiTokens | number }}</p>
          }
          <div class="actions">
            @for (plan of plans(); track plan.code) {
              <button mat-stroked-button (click)="changePlan(plan.code)">{{ plan.name }}</button>
            }
          </div>
        </mat-card-content>
      </mat-card>
      <mat-card>
        <mat-card-header><mat-card-title>Add member</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="addMember()">
            <mat-form-field appearance="outline" class="full"><mat-label>Full name</mat-label><input matInput formControlName="fullName" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Email</mat-label><input matInput formControlName="email" /></mat-form-field>
            <mat-form-field appearance="outline" class="full"><mat-label>Temporary password</mat-label><input matInput type="password" formControlName="temporaryPassword" /></mat-form-field>
            <button mat-flat-button color="primary" type="submit">Add member</button>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
    @if (message()) { <p class="msg">{{ message() }}</p> }
    <mat-card>
      <mat-card-header><mat-card-title>Members</mat-card-title></mat-card-header>
      <mat-card-content>
        @for (m of members(); track m.id) {
          <div class="member">
            <div>
              <strong>{{ m.fullName }}</strong>
              <div class="muted">{{ m.email }}</div>
            </div>
            <div class="muted">{{ m.roles?.join(', ') }}</div>
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin: 1rem 0; }
      .full { width: 100%; }
      .actions { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 0.75rem; }
      .member { display: flex; justify-content: space-between; padding: 0.75rem 0; border-bottom: 1px solid #e2e8f0; }
      .msg { color: #0f766e; }
      @media (max-width: 900px) { .row { grid-template-columns: 1fr; } }
    `,
  ],
})
export class SettingsComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly members = signal<any[]>([]);
  readonly plans = signal<any[]>([]);
  readonly subscription = signal<any | null>(null);
  readonly message = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    temporaryPassword: ['', [Validators.required, Validators.minLength(8)]],
  });

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.get<any[]>('/api/v1/org/members').subscribe({ next: (m) => this.members.set(m || []) });
    this.api.get<any[]>('/api/v1/billing/plans').subscribe({ next: (p) => this.plans.set(p || []) });
    this.api.get<any>('/api/v1/billing/subscription').subscribe({ next: (s) => this.subscription.set(s) });
  }

  addMember(): void {
    if (this.form.invalid) return;
    this.api
      .post('/api/v1/org/members', { ...this.form.getRawValue(), roles: ['CANDIDATE', 'MEMBER'] })
      .subscribe({
        next: () => {
          this.message.set('Member added');
          this.form.reset();
          this.reload();
        },
        error: (e) => this.message.set(e?.error?.detail || 'Failed to add member'),
      });
  }

  changePlan(planCode: string): void {
    this.api.post('/api/v1/billing/subscription/change-plan', { planCode }).subscribe({
      next: () => {
        this.message.set('Plan updated');
        this.reload();
      },
      error: (e) => this.message.set(e?.error?.detail || 'Plan change failed'),
    });
  }
}
