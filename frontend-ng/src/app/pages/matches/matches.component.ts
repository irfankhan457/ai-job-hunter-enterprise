import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-matches',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatChipsModule, DecimalPipe],
  template: `
    <div class="head">
      <div>
        <h1>Matches</h1>
        <p class="muted">Deterministic weighted scoring against active job postings.</p>
      </div>
      <button mat-flat-button color="primary" (click)="run()" [disabled]="running()">
        {{ running() ? 'Scoring...' : 'Run matching' }}
      </button>
    </div>
    <div class="list">
      @for (m of matches(); track m.id) {
        <mat-card>
          <mat-card-content>
            <div class="row">
              <div>
                <h3>{{ m.jobTitle || 'Job' }}</h3>
                <p class="muted">{{ m.company }} @if (m.location) { · {{ m.location }} }</p>
              </div>
              <mat-chip>{{ m.score | number: '1.1-1' }}</mat-chip>
            </div>
            <pre>{{ m.explanation }}</pre>
          </mat-card-content>
        </mat-card>
      } @empty {
        <p class="muted">No matches yet.</p>
      }
    </div>
  `,
  styles: [
    `
      .head { display: flex; justify-content: space-between; gap: 1rem; align-items: end; margin-bottom: 1rem; }
      .muted { color: #64748b; }
      .list { display: grid; gap: 0.75rem; }
      .row { display: flex; justify-content: space-between; gap: 1rem; }
      pre { white-space: pre-wrap; background: #f1f5f9; padding: 0.75rem; border-radius: 0.75rem; }
    `,
  ],
})
export class MatchesComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly matches = signal<any[]>([]);
  readonly running = signal(false);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.get<any[]>('/api/v1/matches').subscribe({ next: (m) => this.matches.set(m || []) });
  }

  run(): void {
    this.running.set(true);
    this.api.post('/api/v1/matches/run', { minScore: 0, includeLlmExplanation: false }).subscribe({
      next: () => {
        this.running.set(false);
        this.load();
      },
      error: () => this.running.set(false),
    });
  }
}
