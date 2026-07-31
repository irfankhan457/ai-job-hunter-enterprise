import { Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ModelAnswerResponse } from '../../api/models/interview-intelligence.models';

@Component({
  selector: 'app-model-answer-panel',
  standalone: true,
  imports: [MatCardModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title>Model answer</mat-card-title>
        @if (answer) {
          <mat-card-subtitle>
            @if (answer.suggestedDurationSec) {
              ~{{ formatDuration(answer.suggestedDurationSec) }}
            }
            @if (answer.confidence) {
              · Confidence {{ answer.confidence }}
            }
            @if (answer.aiProvider) {
              · {{ answer.aiProvider }}
            }
          </mat-card-subtitle>
        }
      </mat-card-header>
      <mat-card-content>
        @if (!answer) {
          <p class="muted">No model answer yet. Generate model answers from the API/tools later.</p>
        } @else {
          <section>
            <h4>Ideal answer</h4>
            <p class="body">{{ answer.body || '—' }}</p>
          </section>
          <section>
            <h4>Key discussion points</h4>
            <ul>
              @for (item of answer.keyDiscussionPoints || []; track item) {
                <li>{{ item }}</li>
              } @empty {
                <li class="muted">None</li>
              }
            </ul>
          </section>
          <section>
            <h4>Important concepts</h4>
            <div class="chips">
              @for (item of answer.importantConcepts || []; track item) {
                <span class="chip">{{ item }}</span>
              } @empty {
                <span class="muted">None</span>
              }
            </div>
          </section>
          <section>
            <h4>Common mistakes</h4>
            <ul>
              @for (item of answer.commonMistakes || []; track item) {
                <li>{{ item }}</li>
              } @empty {
                <li class="muted">None</li>
              }
            </ul>
          </section>
          <section>
            <h4>Follow-up topics</h4>
            <ul>
              @for (item of answer.followUpTopics || []; track item) {
                <li>{{ item }}</li>
              } @empty {
                <li class="muted">None</li>
              }
            </ul>
          </section>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .muted {
        color: #94a3b8;
      }
      .body {
        white-space: pre-wrap;
        line-height: 1.55;
        color: #1e293b;
      }
      h4 {
        margin: 0.85rem 0 0.35rem;
        font-size: 0.85rem;
        color: #475569;
      }
      ul {
        margin: 0;
        padding-left: 1.1rem;
        color: #334155;
        font-size: 0.9rem;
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
        background: #e0e7ff;
        color: #3730a3;
      }
    `,
  ],
})
export class ModelAnswerPanelComponent {
  @Input() answer: ModelAnswerResponse | null = null;

  formatDuration(sec: number): string {
    if (sec < 60) {
      return `${sec}s`;
    }
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return s ? `${m}m ${s}s` : `${m}m`;
  }
}
