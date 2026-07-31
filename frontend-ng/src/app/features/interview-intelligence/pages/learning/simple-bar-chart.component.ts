import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ChartPoint } from '../../api/learning-dashboard.util';

/** Lightweight Material-friendly bar visualization (no chart library). */
@Component({
  selector: 'app-simple-bar-chart',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DecimalPipe, MatCardModule],
  template: `
    <mat-card appearance="outlined" class="card">
      @if (title) {
        <mat-card-header>
          <mat-card-title>{{ title }}</mat-card-title>
          @if (subtitle) {
            <mat-card-subtitle>{{ subtitle }}</mat-card-subtitle>
          }
        </mat-card-header>
      }
      <mat-card-content>
        @if (!points.length) {
          <p class="muted">No data yet.</p>
        } @else {
          <div class="bars" [style.height.px]="height">
            @for (p of points; track p.label) {
              <div class="col" [title]="p.label + ': ' + p.value">
                <div class="bar" [style.height.%]="barHeight(p.value)"></div>
                <div class="val">{{ p.value | number: '1.0-0' }}</div>
                <div class="lab">{{ p.label }}</div>
              </div>
            }
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .card {
        height: 100%;
      }
      .muted {
        color: #94a3b8;
        margin: 0;
      }
      .bars {
        display: flex;
        align-items: flex-end;
        gap: 0.45rem;
        padding-top: 0.5rem;
      }
      .col {
        flex: 1;
        min-width: 0;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: flex-end;
        height: 100%;
      }
      .bar {
        width: 100%;
        max-width: 40px;
        background: linear-gradient(180deg, #60a5fa, #2563eb);
        border-radius: 6px 6px 0 0;
        min-height: 3px;
      }
      .val {
        font-size: 0.7rem;
        font-weight: 700;
        margin-top: 0.25rem;
        color: #334155;
      }
      .lab {
        font-size: 0.65rem;
        color: #94a3b8;
        max-width: 100%;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    `,
  ],
})
export class SimpleBarChartComponent {
  @Input() title = '';
  @Input() subtitle = '';
  @Input() points: ChartPoint[] = [];
  @Input() height = 140;
  @Input() maxValue: number | null = null;

  barHeight(value: number): number {
    const max =
      this.maxValue ??
      Math.max(100, ...this.points.map((p) => p.value), 1);
    return Math.max(2, Math.min(100, (value / max) * 100));
  }
}
