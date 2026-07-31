import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ToastService } from '../../../../core/toast.service';
import {
  InterviewLearningApiService,
  LearningDashboardBundle,
} from '../../api/interview-learning-api.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { LearningPlanItemDto } from '../../api/models/interview-intelligence.models';
import { PrepListRow } from '../../api/prep-metadata.util';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';
import { LearningOverviewComponent } from './learning-overview.component';
import { LearningPlanComponent } from './learning-plan.component';
import { LearningRecommendationsComponent } from './learning-recommendations.component';
import { ProgressAnalyticsComponent } from './progress-analytics.component';
import { SkillGapsComponent } from './skill-gaps.component';
import { WeaknessAnalysisComponent } from './weakness-analysis.component';

@Component({
  selector: 'app-learning-dashboard-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    MatIconModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
    LearningOverviewComponent,
    SkillGapsComponent,
    LearningPlanComponent,
    WeaknessAnalysisComponent,
    ProgressAnalyticsComponent,
    LearningRecommendationsComponent,
  ],
  template: `
    <app-ii-page-title
      title="Learning dashboard"
      subtitle="Readiness, skill gaps, learning plan, and progress analytics."
    >
      <button mat-stroked-button type="button" (click)="reload()" [disabled]="!prepId() || loading()">
        <mat-icon>refresh</mat-icon>
        Refresh
      </button>
    </app-ii-page-title>

    <div class="prep-picker">
      <mat-form-field appearance="outline" class="full">
        <mat-label>Preparation workspace</mat-label>
        <mat-select [formControl]="prepCtrl">
          @for (p of preps(); track p.id) {
            <mat-option [value]="p.id">{{ p.name }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
    </div>

    @if (prepsLoading()) {
      <app-ii-skeleton-loader [count]="4" />
    } @else if (!preps().length) {
      <app-ii-empty-state
        icon="psychology"
        title="No preparations available"
        message="Create a preparation workspace and generate questions before viewing learning insights."
      >
        <a mat-flat-button color="primary" routerLink="/app/preparations/new">Create preparation</a>
      </app-ii-empty-state>
    } @else if (!prepId()) {
      <app-ii-empty-state
        icon="touch_app"
        title="Select a preparation"
        message="Choose a workspace to load readiness, gaps, and your learning plan."
      />
    } @else if (loading()) {
      <app-ii-skeleton-loader [count]="8" />
    } @else if (error()) {
      <app-ii-error-panel title="Could not load learning dashboard" [message]="error()!" (retry)="reload()" />
    } @else if (bundle(); as data) {
      <app-learning-overview [metrics]="data.overview" />

      <div class="stack">
        <app-skill-gaps [gaps]="data.gaps" />
        <app-learning-plan
          [plan]="data.plan"
          [busy]="planBusy()"
          [updatingId]="updatingItemId()"
          (markComplete)="markComplete($event)"
          (generate)="generatePlan()"
          (refresh)="refreshPlan()"
        />
        <app-weakness-analysis
          [gaps]="data.gaps"
          [practiceTrend]="data.charts.practiceScores"
        />
        <app-progress-analytics
          [readinessBreakdown]="data.charts.readinessBreakdown"
          [readinessTrend]="data.charts.readinessTrend"
          [practiceScores]="data.charts.practiceScores"
          [mockScores]="data.charts.mockScores"
          [completion]="data.charts.completion"
        />
        <app-learning-recommendations
          [recommendations]="data.recommendations"
          [prepId]="prepId()!"
        />
      </div>
    }
  `,
  styles: [
    `
      .prep-picker {
        margin-bottom: 1rem;
      }
      .full {
        width: 100%;
        max-width: 480px;
      }
      .stack {
        display: grid;
        gap: 1rem;
      }
    `,
  ],
})
export class LearningDashboardPage implements OnInit {
  private readonly learningApi = inject(InterviewLearningApiService);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly toast = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly preps = signal<PrepListRow[]>([]);
  readonly prepsLoading = signal(true);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly bundle = signal<LearningDashboardBundle | null>(null);
  readonly prepId = signal<string | null>(null);
  readonly planBusy = signal(false);
  readonly updatingItemId = signal<string | null>(null);

  readonly prepCtrl = new FormControl('', { nonNullable: true });

  ngOnInit(): void {
    this.prepCtrl.valueChanges.subscribe((id) => {
      if (id) {
        this.router.navigate([], {
          relativeTo: this.route,
          queryParams: { prepId: id },
          queryParamsHandling: 'merge',
          replaceUrl: true,
        });
        this.load(id);
      }
    });

    this.prepsLoading.set(true);
    this.prepApi.listPrepRows(0, 50).subscribe({
      next: (rows) => {
        const active = rows.filter((r) => r.status !== 'ARCHIVED');
        this.preps.set(active);
        this.prepsLoading.set(false);
        const q = this.route.snapshot.queryParamMap.get('prepId');
        const initial =
          (q && active.some((a) => a.id === q) && q) || active[0]?.id || '';
        if (initial) {
          this.prepCtrl.setValue(initial, { emitEvent: true });
        }
      },
      error: () => {
        this.prepsLoading.set(false);
        this.error.set('Failed to load preparations.');
      },
    });
  }

  reload(): void {
    const id = this.prepId();
    if (id) {
      this.load(id);
    }
  }

  load(prepId: string): void {
    this.prepId.set(prepId);
    this.loading.set(true);
    this.error.set(null);
    this.learningApi.loadDashboard(prepId).subscribe({
      next: (data) => {
        this.bundle.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.bundle.set(null);
        this.error.set(err?.error?.detail || err?.message || 'Failed to load learning data.');
      },
    });
  }

  markComplete(item: LearningPlanItemDto): void {
    const prepId = this.prepId();
    if (!prepId) {
      return;
    }
    this.updatingItemId.set(item.id);
    this.learningApi.updateItem(prepId, item.id, { status: 'DONE' }).subscribe({
      next: () => {
        this.updatingItemId.set(null);
        this.toast.success(`Marked “${item.topic}” complete.`);
        this.load(prepId);
      },
      error: (err) => {
        this.updatingItemId.set(null);
        this.toast.error(err?.error?.detail || 'Could not update learning item.');
      },
    });
  }

  generatePlan(): void {
    const prepId = this.prepId();
    if (!prepId) {
      return;
    }
    this.planBusy.set(true);
    this.learningApi.generatePlan(prepId).subscribe({
      next: () => {
        this.planBusy.set(false);
        this.toast.success('Learning plan generated.');
        this.load(prepId);
      },
      error: (err) => {
        this.planBusy.set(false);
        this.toast.error(err?.error?.detail || 'Generate plan failed.');
      },
    });
  }

  refreshPlan(): void {
    const prepId = this.prepId();
    if (!prepId) {
      return;
    }
    this.planBusy.set(true);
    this.learningApi.refreshPlan(prepId).subscribe({
      next: () => {
        this.planBusy.set(false);
        this.toast.success('Learning plan refreshed.');
        this.load(prepId);
      },
      error: (err) => {
        this.planBusy.set(false);
        this.toast.error(err?.error?.detail || 'Refresh plan failed.');
      },
    });
  }
}
