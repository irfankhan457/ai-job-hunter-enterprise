import { Component, Input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { RouterLink } from '@angular/router';
import { LearningRecommendations } from '../../api/learning-dashboard.util';

@Component({
  selector: 'app-learning-recommendations',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, RouterLink],
  template: `
    @if (recommendations) {
      <mat-card appearance="outlined">
        <mat-card-header>
          <mat-card-title>Recommendations</mat-card-title>
          <mat-card-subtitle>What to do next for interview readiness</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content class="grid">
          <section>
            <h3>Next practice topics</h3>
            <ul>
              @for (t of recommendations.nextPracticeTopics; track t) {
                <li>{{ t }}</li>
              } @empty {
                <li class="muted">Complete practice and generate a plan for topics.</li>
              }
            </ul>
            <a mat-stroked-button color="primary" [routerLink]="['/app/practice', prepId]">
              Open practice
            </a>
          </section>
          <section>
            <h3>Next mock recommendation</h3>
            <p>{{ recommendations.nextMockAdvice }}</p>
            <a mat-stroked-button color="primary" routerLink="/app/mock/new" [queryParams]="{ prepId }">
              Start mock
            </a>
          </section>
          <section class="span">
            <h3>Interview readiness advice</h3>
            <p>{{ recommendations.readinessAdvice }}</p>
            @if (recommendations.roadmapSummary) {
              <p class="roadmap">{{ recommendations.roadmapSummary }}</p>
            }
          </section>
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 1rem;
      }
      .span {
        grid-column: 1 / -1;
      }
      h3 {
        margin: 0 0 0.5rem;
        font-size: 0.95rem;
      }
      p,
      ul {
        color: #334155;
        line-height: 1.5;
      }
      .muted {
        color: #94a3b8;
      }
      .roadmap {
        margin-top: 0.5rem;
        padding: 0.65rem 0.75rem;
        background: #eff6ff;
        border-radius: 8px;
        color: #1e3a8a;
      }
      a[mat-stroked-button] {
        margin-top: 0.5rem;
      }
      @media (max-width: 800px) {
        .grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class LearningRecommendationsComponent {
  @Input() recommendations: LearningRecommendations | null = null;
  @Input() prepId = '';
}
