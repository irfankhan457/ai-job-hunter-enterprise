import { DecimalPipe } from '@angular/common';
import { Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { PracticeEvaluationResponse } from '../../api/models/interview-intelligence.models';

@Component({
  selector: 'app-critique-result',
  standalone: true,
  imports: [DecimalPipe, MatCardModule, MatProgressBarModule],
  template: `
    @if (!critique) {
      <mat-card appearance="outlined">
        <mat-card-content class="empty">No critique yet. Submit an answer to evaluate.</mat-card-content>
      </mat-card>
    } @else {
      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Critique result</mat-card-title>
          <mat-card-subtitle>
            @if (critique.overallScore !== null && critique.overallScore !== undefined) {
              Overall {{ critique.overallScore | number: '1.0-0' }}
            } @else {
              Submitted — not yet scored
            }
            @if (critique.confidence) {
              · Confidence {{ critique.confidence }}
            }
            @if (critique.aiProvider) {
              · {{ critique.aiProvider }}
            }
          </mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          @if (critique.evaluationSummary) {
            <p class="summary">{{ critique.evaluationSummary }}</p>
          }
          <div class="scores">
            <div>
              <div class="label">Technical accuracy</div>
              <mat-progress-bar mode="determinate" [value]="score(critique.technicalAccuracy)" />
              <div class="num">{{ fmt(critique.technicalAccuracy) }}</div>
            </div>
            <div>
              <div class="label">Communication</div>
              <mat-progress-bar mode="determinate" [value]="score(critique.communicationQuality)" />
              <div class="num">{{ fmt(critique.communicationQuality) }}</div>
            </div>
            <div>
              <div class="label">Completeness</div>
              <mat-progress-bar mode="determinate" [value]="score(critique.completeness)" />
              <div class="num">{{ fmt(critique.completeness) }}</div>
            </div>
          </div>

          <div class="lists">
            <section>
              <h4>Strengths</h4>
              <ul>
                @for (s of critique.strengths || []; track s) {
                  <li>{{ s }}</li>
                } @empty {
                  <li class="muted">None listed</li>
                }
              </ul>
            </section>
            <section>
              <h4>Weaknesses</h4>
              <ul>
                @for (s of critique.weaknesses || []; track s) {
                  <li>{{ s }}</li>
                } @empty {
                  <li class="muted">None listed</li>
                }
              </ul>
            </section>
            <section>
              <h4>Missing concepts</h4>
              <ul>
                @for (s of critique.missingConcepts || []; track s) {
                  <li>{{ s }}</li>
                } @empty {
                  <li class="muted">None listed</li>
                }
              </ul>
            </section>
            <section>
              <h4>Improvement suggestions</h4>
              <ul>
                @for (s of critique.improvementSuggestions || []; track s) {
                  <li>{{ s }}</li>
                } @empty {
                  <li class="muted">None listed</li>
                }
              </ul>
            </section>
            <section class="span2">
              <h4>Follow-up practice</h4>
              <ul>
                @for (s of critique.followUpPractice || []; track s) {
                  <li>{{ s }}</li>
                } @empty {
                  <li class="muted">None listed</li>
                }
              </ul>
            </section>
          </div>
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [
    `
      .empty {
        color: #64748b;
      }
      .summary {
        line-height: 1.5;
        color: #334155;
      }
      .scores {
        display: grid;
        gap: 0.75rem;
        margin: 1rem 0;
      }
      .label {
        font-size: 0.75rem;
        color: #64748b;
        margin-bottom: 0.25rem;
      }
      .num {
        font-size: 0.8rem;
        margin-top: 0.2rem;
        color: #475569;
      }
      .lists {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 0.75rem 1rem;
      }
      .span2 {
        grid-column: span 2;
      }
      h4 {
        margin: 0 0 0.35rem;
        font-size: 0.85rem;
      }
      ul {
        margin: 0;
        padding-left: 1.1rem;
        color: #334155;
        font-size: 0.9rem;
      }
      .muted {
        color: #94a3b8;
        list-style: none;
        margin-left: -1.1rem;
      }
      @media (max-width: 700px) {
        .lists,
        .span2 {
          grid-template-columns: 1fr;
          grid-column: auto;
        }
      }
    `,
  ],
})
export class CritiqueResultComponent {
  @Input() critique: PracticeEvaluationResponse | null = null;

  score(v: number | null | undefined): number {
    return typeof v === 'number' ? Math.max(0, Math.min(100, v)) : 0;
  }

  fmt(v: number | null | undefined): string {
    return typeof v === 'number' ? `${Math.round(v)}` : '—';
  }
}
