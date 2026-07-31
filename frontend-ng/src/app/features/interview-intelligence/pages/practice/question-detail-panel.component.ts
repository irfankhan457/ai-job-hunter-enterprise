import { Component, Input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import {
  QuestionEnrichmentResponse,
  QuestionResponse,
} from '../../api/models/interview-intelligence.models';

@Component({
  selector: 'app-question-detail-panel',
  standalone: true,
  imports: [MatCardModule],
  template: `
    @if (!question) {
      <mat-card appearance="outlined">
        <mat-card-content class="muted">Select a question to view details.</mat-card-content>
      </mat-card>
    } @else {
      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Question details</mat-card-title>
          <mat-card-subtitle>
            {{ question.category || '—' }} · {{ question.difficulty || '—' }}
            @if (enrichment) {
              · AI enriched
            }
          </mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <section>
            <h4>Original question</h4>
            <p class="body">{{ question.body }}</p>
          </section>

          @if (enrichment?.improvedWording) {
            <section>
              <h4>AI enriched wording</h4>
              <p class="body enriched">{{ enrichment!.improvedWording }}</p>
            </section>
          }

          @if (enrichment?.questionIntent) {
            <section>
              <h4>Intent</h4>
              <p>{{ enrichment!.questionIntent }}</p>
            </section>
          }

          <section>
            <h4>Hints</h4>
            <ul>
              @for (h of enrichment?.interviewHints || []; track h) {
                <li>{{ h }}</li>
              } @empty {
                <li class="muted">No hints available</li>
              }
            </ul>
          </section>

          <section>
            <h4>Expected discussion</h4>
            <ul>
              @for (t of enrichment?.discussionTopics || []; track t) {
                <li>{{ t }}</li>
              } @empty {
                <li class="muted">No discussion topics yet</li>
              }
            </ul>
          </section>

          @if ((question.tags || []).length) {
            <section>
              <h4>Tags</h4>
              <div class="chips">
                @for (t of question.tags; track t) {
                  <span class="chip">{{ t }}</span>
                }
              </div>
            </section>
          }
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [
    `
      .muted {
        color: #94a3b8;
      }
      h4 {
        margin: 0.85rem 0 0.35rem;
        font-size: 0.85rem;
        color: #475569;
      }
      .body {
        white-space: pre-wrap;
        line-height: 1.55;
        color: #0f172a;
      }
      .enriched {
        background: #eff6ff;
        border-left: 3px solid #3b82f6;
        padding: 0.65rem 0.75rem;
        border-radius: 0 8px 8px 0;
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
        background: #e2e8f0;
        color: #334155;
      }
    `,
  ],
})
export class QuestionDetailPanelComponent {
  @Input() question: QuestionResponse | null = null;
  @Input() enrichment: QuestionEnrichmentResponse | null = null;
}
