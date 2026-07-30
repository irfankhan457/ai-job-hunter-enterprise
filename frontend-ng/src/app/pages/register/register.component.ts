import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <div class="center">
      <mat-card>
        <mat-card-header><mat-card-title>Create organization</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="submit()">
            <mat-form-field appearance="outline" class="full">
              <mat-label>Organization name</mat-label>
              <input matInput formControlName="organizationName" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="full">
              <mat-label>Slug</mat-label>
              <input matInput formControlName="organizationSlug" placeholder="acme-corp" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="full">
              <mat-label>Your name</mat-label>
              <input matInput formControlName="fullName" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="full">
              <mat-label>Work email</mat-label>
              <input matInput type="email" formControlName="email" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="full">
              <mat-label>Password</mat-label>
              <input matInput type="password" formControlName="password" />
            </mat-form-field>
            @if (error()) {
              <p class="error">{{ error() }}</p>
            }
            <button mat-flat-button color="primary" class="full" [disabled]="form.invalid || loading()">
              {{ loading() ? 'Creating...' : 'Create organization' }}
            </button>
          </form>
          <p class="hint">Already registered? <a routerLink="/login">Sign in</a></p>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [
    `
      .center { min-height: 100vh; display: grid; place-items: center; padding: 1rem; }
      mat-card { width: min(480px, 100%); }
      .full { width: 100%; }
      form { display: grid; gap: 0.35rem; margin-top: 1rem; }
      .error { color: #dc2626; }
      .hint { margin-top: 1rem; color: #64748b; }
    `,
  ],
})
export class RegisterComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    organizationName: ['', [Validators.required, Validators.minLength(2)]],
    organizationSlug: ['', [Validators.required, Validators.pattern(/^[a-z0-9]+(?:-[a-z0-9]+)*$/)]],
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set(null);
    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/app'),
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || 'Registration failed');
      },
    });
  }
}
