import { Component, Input } from '@angular/core';
import { ChartPoint } from '../../api/learning-dashboard.util';
import { SimpleBarChartComponent } from './simple-bar-chart.component';

@Component({
  selector: 'app-progress-analytics',
  standalone: true,
  imports: [SimpleBarChartComponent],
  template: `
    <div class="grid">
      <app-simple-bar-chart
        title="Readiness breakdown"
        subtitle="Deterministic formula dimensions"
        [points]="readinessBreakdown"
        [height]="150"
      />
      <app-simple-bar-chart
        title="Readiness trend"
        subtitle="Relative trend from learning events"
        [points]="readinessTrend"
        [height]="150"
      />
      <app-simple-bar-chart
        title="Practice scores"
        subtitle="Recent practice evaluations"
        [points]="practiceScores"
        [height]="150"
      />
      <app-simple-bar-chart
        title="Mock scores"
        subtitle="Completed mock overall scores"
        [points]="mockScores"
        [height]="150"
      />
      <app-simple-bar-chart
        title="Completion %"
        subtitle="Learning · Practice · Mocks"
        [points]="completion"
        [height]="150"
        [maxValue]="100"
      />
    </div>
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 0.75rem;
        margin-bottom: 1rem;
      }
      @media (max-width: 900px) {
        .grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class ProgressAnalyticsComponent {
  @Input() readinessBreakdown: ChartPoint[] = [];
  @Input() readinessTrend: ChartPoint[] = [];
  @Input() practiceScores: ChartPoint[] = [];
  @Input() mockScores: ChartPoint[] = [];
  @Input() completion: ChartPoint[] = [];
}
