import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { LearningOverviewMetrics } from '../../api/learning-dashboard.util';

@Component({
  selector: 'app-learning-overview',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DecimalPipe, MatCardModule, MatProgressBarModule],
  template: `
    @if (metrics) {
      <div class="grid">
        <mat-card appearance="outlined" class="hero">
          <mat-card-content>
            <div class="label">Overall readiness</div>
            <div class="score">{{ metrics.readinessScore | number: '1.0-0' }}</div>
            <mat-progress-bar mode="determinate" [value]="metrics.readinessScore" />
          </mat-card-content>
        </mat-card>
        <mat-card appearance="outlined">
          <mat-card-content>
            <div class="label">Learning progress</div>
            <div class="value">
              {{ metrics.learningDone }}/{{ metrics.learningTotal }}
              <span class="pct">{{ metrics.learningProgressPct | number: '1.0-0' }}%</span>
            </div>
            <mat-progress-bar mode="determinate" [value]="metrics.learningProgressPct" />
          </mat-card-content>
        </mat-card>
        <mat-card appearance="outlined">
          <mat-card-content>
            <div class="label">Practice completion</div>
            <div class="value">
              {{ metrics.practiceCount }} answers
              <span class="pct">{{ metrics.practiceCompletionPct | number: '1.0-0' }}%</span>
            </div>
            <mat-progress-bar mode="determinate" [value]="metrics.practiceCompletionPct" />
          </mat-card-content>
        </mat-card>
        <mat-card appearance="outlined">
          <mat-card-content>
            <div class="label">Mock completion</div>
            <div class="value">
              {{ metrics.mockCompletedCount }} done
              <span class="pct">{{ metrics.mockCompletionPct | number: '1.0-0' }}%</span>
            </div>
            <mat-progress-bar mode="determinate" [value]="metrics.mockCompletionPct" />
          </mat-card-content>
        </mat-card>
        <mat-card appearance="outlined">
          <mat-card-content>
            <div class="label">Avg practice score</div>
            <div class="value big">
              {{ metrics.averagePracticeScore === null ? '—' : (metrics.averagePracticeScore | number: '1.0-0') }}
            </div>
          </mat-card-content>
        </mat-card>
        <mat-card appearance="outlined">
          <mat-card-content>
            <div class="label">Avg mock score</div>
            <div class="value big">
              {{ metrics.averageMockScore === null ? '—' : (metrics.averageMockScore | number: '1.0-0') }}
            </div>
          </mat-card-content>
        </mat-card>
      </div>
    }
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 0.75rem;
        margin-bottom: 1rem;
      }
      .hero {
        grid-column: span 1;
      }
      .label {
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: #64748b;
      }
      .score {
        font-size: 2.4rem;
        font-weight: 800;
        margin: 0.25rem 0 0.5rem;
        color: #0f172a;
      }
      .value {
        font-size: 1.15rem;
        font-weight: 700;
        margin: 0.35rem 0 0.5rem;
        display: flex;
        justify-content: space-between;
        align-items: baseline;
        gap: 0.5rem;
      }
      .value.big {
        font-size: 1.75rem;
      }
      .pct {
        font-size: 0.9rem;
        color: #64748b;
        font-weight: 600;
      }
      @media (max-width: 900px) {
        .grid {
          grid-template-columns: 1fr 1fr;
        }
      }
      @media (max-width: 600px) {
        .grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class LearningOverviewComponent {
  @Input() metrics: LearningOverviewMetrics | null = null;
}
