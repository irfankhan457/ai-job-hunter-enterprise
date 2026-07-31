import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { formatCountdown, formatDuration } from '../../api/mock-workspace.util';

@Component({
  selector: 'app-mock-live-progress',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DecimalPipe, MatCardModule, MatProgressBarModule],
  template: `
    <mat-card appearance="outlined" class="card">
      <mat-card-content class="row">
        <div>
          <div class="label">Completed</div>
          <div class="value">{{ answered }}/{{ total }}</div>
        </div>
        <div>
          <div class="label">Avg score</div>
          <div class="value">{{ avgScore === null ? '—' : (avgScore | number: '1.0-0') }}</div>
        </div>
        <div>
          <div class="label">Elapsed</div>
          <div class="value">{{ formatDuration(elapsedSec) }}</div>
        </div>
        <div>
          <div class="label">Question timer</div>
          <div class="value" [class.warn]="countdownSec <= 15 && countdownSec > 0">
            {{ formatCountdown(countdownSec) }}
          </div>
        </div>
        <div class="bar">
          <div class="label">Session progress {{ percent }}%</div>
          <mat-progress-bar mode="determinate" [value]="percent" />
        </div>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .card {
        margin-bottom: 0.75rem;
      }
      .row {
        display: grid;
        grid-template-columns: repeat(4, 1fr) 1.4fr;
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
        font-size: 1.2rem;
        font-weight: 700;
      }
      .warn {
        color: #b91c1c;
      }
      @media (max-width: 900px) {
        .row {
          grid-template-columns: 1fr 1fr;
        }
        .bar {
          grid-column: 1 / -1;
        }
      }
    `,
  ],
})
export class MockLiveProgressComponent {
  @Input() answered = 0;
  @Input() total = 0;
  @Input() avgScore: number | null = null;
  @Input() elapsedSec = 0;
  @Input() countdownSec = 0;
  @Input() percent = 0;

  readonly formatDuration = formatDuration;
  readonly formatCountdown = formatCountdown;
}
