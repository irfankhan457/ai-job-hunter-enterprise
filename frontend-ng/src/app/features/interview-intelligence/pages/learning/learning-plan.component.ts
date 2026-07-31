import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { LearningPlanItemDto, LearningPlanResponse } from '../../api/models/interview-intelligence.models';
import { isItemDone, itemMinutes, planPriorityLabel } from '../../api/learning-dashboard.util';

@Component({
  selector: 'app-learning-plan',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatCheckboxModule, MatProgressBarModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title>Learning plan</mat-card-title>
        <mat-card-subtitle>
          @if (plan) {
            v{{ plan.planVersion }} · {{ plan.totalItems }} items ·
            ~{{ plan.estimatedTotalMinutes || totalMinutes() }} min
          } @else {
            No plan loaded
          }
        </mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        @if (plan?.roadmapSummary) {
          <p class="roadmap">{{ plan!.roadmapSummary }}</p>
        }
        @if (!items().length) {
          <p class="muted">No learning items yet. Generate or refresh a plan.</p>
        } @else {
          <div class="list">
            @for (item of items(); track item.id) {
              <div class="item" [class.done]="isItemDone(item)">
                <div class="row">
                  <div class="main">
                    <div class="topic">{{ item.topic }}</div>
                    <div class="meta">
                      Priority: {{ planPriorityLabel(item.priority) }}
                      · Effort: {{ itemMinutes(item) }} min
                      · {{ item.status }}
                    </div>
                    @if (item.recommendation) {
                      <div class="rec">{{ item.recommendation }}</div>
                    }
                    @if (item.rationale) {
                      <div class="rationale">{{ item.rationale }}</div>
                    }
                  </div>
                  <button
                    mat-stroked-button
                    color="primary"
                    type="button"
                    [disabled]="isItemDone(item) || updatingId === item.id"
                    (click)="markComplete.emit(item)"
                  >
                    {{ isItemDone(item) ? 'Done' : updatingId === item.id ? 'Saving…' : 'Mark complete' }}
                  </button>
                </div>
              </div>
            }
          </div>
        }
      </mat-card-content>
      <mat-card-actions align="end">
        <button mat-button type="button" (click)="refresh.emit()" [disabled]="busy">
          Refresh plan
        </button>
        <button mat-flat-button color="primary" type="button" (click)="generate.emit()" [disabled]="busy">
          Generate plan
        </button>
      </mat-card-actions>
    </mat-card>
  `,
  styles: [
    `
      .roadmap {
        color: #334155;
        line-height: 1.5;
        margin: 0 0 0.75rem;
      }
      .muted {
        color: #94a3b8;
      }
      .list {
        display: grid;
        gap: 0.5rem;
      }
      .item {
        border: 1px solid #e2e8f0;
        border-radius: 10px;
        padding: 0.65rem 0.75rem;
        background: #fff;
      }
      .item.done {
        opacity: 0.7;
        background: #f8fafc;
      }
      .row {
        display: flex;
        gap: 0.75rem;
        align-items: flex-start;
        justify-content: space-between;
      }
      .topic {
        font-weight: 700;
        color: #0f172a;
      }
      .meta {
        font-size: 0.8rem;
        color: #64748b;
        margin-top: 0.2rem;
      }
      .rec {
        margin-top: 0.35rem;
        font-size: 0.9rem;
        color: #1e40af;
      }
      .rationale {
        margin-top: 0.2rem;
        font-size: 0.85rem;
        color: #475569;
      }
      @media (max-width: 700px) {
        .row {
          flex-direction: column;
        }
      }
    `,
  ],
})
export class LearningPlanComponent {
  @Input() plan: LearningPlanResponse | null = null;
  @Input() busy = false;
  @Input() updatingId: string | null = null;
  @Output() readonly markComplete = new EventEmitter<LearningPlanItemDto>();
  @Output() readonly generate = new EventEmitter<void>();
  @Output() readonly refresh = new EventEmitter<void>();

  readonly isItemDone = isItemDone;
  readonly itemMinutes = itemMinutes;
  readonly planPriorityLabel = planPriorityLabel;

  items(): LearningPlanItemDto[] {
    return (this.plan?.items || [])
      .slice()
      .sort((a, b) => (a.priority ?? 99) - (b.priority ?? 99));
  }

  totalMinutes(): number {
    return this.items().reduce((sum, i) => sum + itemMinutes(i), 0);
  }
}
