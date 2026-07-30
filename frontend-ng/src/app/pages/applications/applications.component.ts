import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

const STAGES = ['SAVED', 'PREPARING', 'APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED', 'WITHDRAWN'];

@Component({
  selector: 'app-applications',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatSelectModule, MatFormFieldModule, FormsModule, DecimalPipe],
  template: `
    <h1>Applications</h1>
    <p class="muted">Kanban tracker with audited stage transitions.</p>
    <mat-card class="seed">
      <mat-card-header><mat-card-title>Create from top matches</mat-card-title></mat-card-header>
      <mat-card-content class="seed-actions">
        @for (m of openMatches(); track m.jobId) {
          <button mat-stroked-button (click)="create(m.jobId)">{{ m.jobTitle }} · {{ m.score | number: '1.0-0' }}</button>
        } @empty {
          <span class="muted">Run matching first.</span>
        }
      </mat-card-content>
    </mat-card>
    <div class="board">
      @for (stage of stages; track stage) {
        <mat-card>
          <mat-card-header>
            <mat-card-title>{{ stage }}</mat-card-title>
            <mat-card-subtitle>{{ byStage()[stage]?.length || 0 }}</mat-card-subtitle>
          </mat-card-header>
          <mat-card-content>
            @for (app of byStage()[stage] || []; track app.id) {
              <div class="card">
                <strong>{{ app.jobTitle }}</strong>
                <div class="muted">{{ app.company }}</div>
                <mat-form-field appearance="outline" class="full">
                  <mat-label>Stage</mat-label>
                  <mat-select [ngModel]="app.stage" (ngModelChange)="transition(app.id, $event)">
                    @for (s of stages; track s) {
                      <mat-option [value]="s">{{ s }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
              </div>
            }
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
  styles: [
    `
      .muted { color: #64748b; }
      .seed { margin: 1rem 0; }
      .seed-actions { display: flex; flex-wrap: wrap; gap: 0.5rem; }
      .board { display: grid; grid-template-columns: repeat(4, minmax(180px, 1fr)); gap: 0.75rem; overflow-x: auto; }
      .card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 0.75rem; padding: 0.75rem; margin-bottom: 0.75rem; }
      .full { width: 100%; }
    `,
  ],
})
export class ApplicationsComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly stages = STAGES;
  readonly apps = signal<any[]>([]);
  readonly matches = signal<any[]>([]);
  readonly byStage = signal<Record<string, any[]>>({});
  readonly openMatches = signal<any[]>([]);

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.get<any[]>('/api/v1/applications').subscribe({
      next: (apps) => {
        this.apps.set(apps || []);
        const map: Record<string, any[]> = {};
        for (const s of STAGES) map[s] = [];
        for (const a of apps || []) map[a.stage] = [...(map[a.stage] || []), a];
        this.byStage.set(map);
        this.refreshOpenMatches();
      },
    });
    this.api.get<any[]>('/api/v1/matches').subscribe({
      next: (m) => {
        this.matches.set(m || []);
        this.refreshOpenMatches();
      },
    });
  }

  create(jobId: string): void {
    this.api.post('/api/v1/applications', { jobId, notes: 'Created from matches' }).subscribe({
      next: () => this.reload(),
    });
  }

  transition(id: string, stage: string): void {
    this.api.post(`/api/v1/applications/${id}/transition`, { stage }).subscribe({
      next: () => this.reload(),
    });
  }

  private refreshOpenMatches(): void {
    const existing = new Set(this.apps().map((a) => a.jobId));
    this.openMatches.set(this.matches().filter((m) => !existing.has(m.jobId)).slice(0, 5));
  }
}
