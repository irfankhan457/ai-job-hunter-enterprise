import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { PracticeProgressSummary } from '../../api/practice-workspace.util';

@Component({
  selector: 'app-practice-progress',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DecimalPipe, MatCardModule, MatProgressBarModule],
  template: `
    @if (summary) {
      <mat-card appearance="outlined" class="card">
        <mat-card-content class="row">
          <div class="metric">
            <div class="label">Answered</div>
            <div class="value">{{ summary.answered }}/{{ summary.total }}</div>
          </div>
          <div class="metric">
            <div class="label">Remaining</div>
            <div class="value">{{ summary.remaining }}</div>
          </div>
          <div class="metric">
            <div class="label">Avg score</div>
            <div class="value">
              {{ summary.averageScore === null ? '—' : (summary.averageScore | number: '1.0-0') }}
            </div>
          </div>
          <div class="bar-wrap">
            <div class="label">Progress {{ summary.percentComplete }}%</div>
            <mat-progress-bar mode="determinate" [value]="summary.percentComplete" />
          </div>
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [
    `
      .card {
        margin-bottom: 0.75rem;
      }
      .row {
        display: grid;
        grid-template-columns: repeat(3, minmax(0, 1fr)) 1.4fr;
        gap: 0.75rem;
        align-items: center;
      }
      .label {
        font-size: 0.7rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: #64748b;
      }
      .value {
        font-size: 1.25rem;
        font-weight: 700;
        color: #0f172a;
      }
      .bar-wrap {
        min-width: 0;
      }
      @media (max-width: 800px) {
        .row {
          grid-template-columns: 1fr 1fr;
        }
        .bar-wrap {
          grid-column: 1 / -1;
        }
      }
    `,
  ],
})
export class PracticeProgressComponent {
  @Input() summary: PracticeProgressSummary | null = null;
}
