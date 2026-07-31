import { Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ClassifiedGap, frequentMissedConcepts, commonMistakes } from '../../api/learning-dashboard.util';
import { ChartPoint } from '../../api/learning-dashboard.util';
import { SimpleBarChartComponent } from './simple-bar-chart.component';

@Component({
  selector: 'app-weakness-analysis',
  standalone: true,
  imports: [MatCardModule, SimpleBarChartComponent],
  template: `
    <div class="grid">
      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Weak areas</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <ul>
            @for (g of weakAreas; track g.topic) {
              <li>
                <strong>{{ g.topic }}</strong>
                <span class="meta"> · {{ g.severity }} · ×{{ g.frequency }}</span>
              </li>
            } @empty {
              <li class="muted">No weak areas detected yet.</li>
            }
          </ul>
        </mat-card-content>
      </mat-card>

      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Frequently missed concepts</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <div class="chips">
            @for (c of missed; track c) {
              <span class="chip">{{ c }}</span>
            } @empty {
              <span class="muted">No missed concepts yet.</span>
            }
          </div>
        </mat-card-content>
      </mat-card>

      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Common mistakes</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <ul>
            @for (m of mistakes; track m) {
              <li>{{ m }}</li>
            } @empty {
              <li class="muted">No recurring mistakes captured yet.</li>
            }
          </ul>
        </mat-card-content>
      </mat-card>

      <app-simple-bar-chart
        title="Improvement trend"
        subtitle="Practice scores over recent attempts"
        [points]="practiceTrend"
        [height]="130"
      />
    </div>
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 0.75rem;
        margin-bottom: 1rem;
      }
      ul {
        margin: 0;
        padding-left: 1.1rem;
      }
      .meta {
        color: #64748b;
        font-size: 0.85rem;
      }
      .muted {
        color: #94a3b8;
        list-style: none;
        margin-left: -1.1rem;
      }
      .chips {
        display: flex;
        flex-wrap: wrap;
        gap: 0.35rem;
      }
      .chip {
        font-size: 0.75rem;
        font-weight: 600;
        padding: 0.2rem 0.55rem;
        border-radius: 999px;
        background: #fee2e2;
        color: #991b1b;
      }
      @media (max-width: 900px) {
        .grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class WeaknessAnalysisComponent {
  @Input() gaps: ClassifiedGap[] = [];
  @Input() practiceTrend: ChartPoint[] = [];

  get weakAreas(): ClassifiedGap[] {
    return this.gaps
      .filter((g) => g.bucket === 'WEAK' || g.bucket === 'MISSING')
      .slice()
      .sort((a, b) => b.frequency - a.frequency)
      .slice(0, 8);
  }

  get missed(): string[] {
    return frequentMissedConcepts(this.gaps);
  }

  get mistakes(): string[] {
    return commonMistakes(this.gaps);
  }
}
