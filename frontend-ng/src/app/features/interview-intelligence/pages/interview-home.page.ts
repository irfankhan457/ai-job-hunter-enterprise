import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { PageTitleComponent } from '../shared/page-title.component';

@Component({
  selector: 'app-interview-home-page',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    PageTitleComponent,
  ],
  template: `
    <div class="ii-page">
      <app-ii-page-title
        title="Interview Intelligence"
        subtitle="Prepare, practice, mock, and track readiness — production-ready workspace suite."
      />

      <div class="grid ii-grid-2" role="list">
        @for (card of cards; track card.path) {
          <mat-card appearance="outlined" role="listitem">
            <mat-card-header>
              <mat-icon mat-card-avatar aria-hidden="true">{{ card.icon }}</mat-icon>
              <mat-card-title>{{ card.title }}</mat-card-title>
              <mat-card-subtitle>{{ card.subtitle }}</mat-card-subtitle>
            </mat-card-header>
            <mat-card-content>
              <p class="ii-muted">{{ card.description }}</p>
            </mat-card-content>
            <mat-card-actions>
              <a mat-flat-button color="primary" [routerLink]="card.path" [attr.aria-label]="'Open ' + card.title">
                Open
              </a>
            </mat-card-actions>
          </mat-card>
        }
      </div>
    </div>
  `,
  styles: [
    `
      .grid {
        margin-bottom: 1rem;
      }
      mat-card-content p {
        margin: 0.35rem 0 0;
        line-height: 1.45;
      }
    `,
  ],
})
export class InterviewHomePage {
  readonly cards = [
    {
      path: '/app/preparations',
      title: 'Preparations',
      subtitle: 'Workspaces',
      icon: 'folder_special',
      description: 'Profile + job prep workspaces, progress, and readiness status.',
    },
    {
      path: '/app/practice',
      title: 'Practice',
      subtitle: 'Answers & critique',
      icon: 'edit_note',
      description: 'Submit practice answers and review AI or heuristic evaluations.',
    },
    {
      path: '/app/mock',
      title: 'Mock interview',
      subtitle: 'Timed sessions',
      icon: 'record_voice_over',
      description: 'Run mock sessions with frozen questions and scored feedback.',
    },
    {
      path: '/app/learning',
      title: 'Learning',
      subtitle: 'Plans & gaps',
      icon: 'psychology',
      description: 'Skill gaps, learning plans, and readiness scoring.',
    },
  ] as const;
}
