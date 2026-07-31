import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ApiService } from '../../../core/api.service';
import { InterviewMockApiService } from './interview-mock-api.service';
import { InterviewPracticeApiService } from './interview-practice-api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import {
  ClassifiedGap,
  LearningOverviewMetrics,
  LearningRecommendations,
  ChartPoint,
  buildOverview,
  buildRecommendations,
  eventsOf,
  mockScoreTrend,
  normalizeGaps,
  practiceScoreTrend,
  readinessBreakdownPoints,
  readinessTrendFromEvents,
} from './learning-dashboard.util';
import {
  LearningPlanItemDto,
  LearningPlanResponse,
  LearningProgressEventDto,
  LearningProgressResponse,
  MockSessionResponse,
  PracticeEvaluationResponse,
  PrepWorkspaceResponse,
  ReadinessScoreResponse,
  RecommendationHistoryResponse,
  SkillGapsResponse,
  UpdateLearningItemRequest,
} from './models/interview-intelligence.models';

const BASE = '/api/v1/interview-intelligence/learning';

export interface LearningDashboardBundle {
  prep: PrepWorkspaceResponse;
  readiness: ReadinessScoreResponse | null;
  progress: LearningProgressResponse | null;
  plan: LearningPlanResponse | null;
  gaps: ClassifiedGap[];
  gapResponse: SkillGapsResponse | null;
  practices: PracticeEvaluationResponse[];
  mocks: MockSessionResponse[];
  recommendationsHistory: LearningPlanItemDto[];
  overview: LearningOverviewMetrics;
  recommendations: LearningRecommendations;
  charts: {
    readinessBreakdown: ChartPoint[];
    readinessTrend: ChartPoint[];
    practiceScores: ChartPoint[];
    mockScores: ChartPoint[];
    completion: ChartPoint[];
  };
  events: LearningProgressEventDto[];
}

@Injectable({ providedIn: 'root' })
export class InterviewLearningApiService {
  private readonly api = inject(ApiService);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly practiceApi = inject(InterviewPracticeApiService);
  private readonly mockApi = inject(InterviewMockApiService);

  generatePlan(prepId: string): Observable<LearningPlanResponse> {
    return this.api.post<LearningPlanResponse>(`${BASE}/plan/${prepId}`, {});
  }

  getPlan(prepId: string): Observable<LearningPlanResponse> {
    return this.api.get<LearningPlanResponse>(`${BASE}/plan/${prepId}`);
  }

  refreshPlan(prepId: string): Observable<LearningPlanResponse> {
    return this.api.post<LearningPlanResponse>(`${BASE}/plan/${prepId}/refresh`, {});
  }

  updateItem(
    prepId: string,
    itemId: string,
    body?: UpdateLearningItemRequest
  ): Observable<LearningPlanItemDto> {
    return this.api.put<LearningPlanItemDto>(
      `${BASE}/plan/${prepId}/items/${itemId}`,
      body ?? {}
    );
  }

  skillGaps(prepId: string): Observable<SkillGapsResponse> {
    return this.api.get<SkillGapsResponse>(`${BASE}/gaps/${prepId}`);
  }

  readinessScore(prepId: string): Observable<ReadinessScoreResponse> {
    return this.api.get<ReadinessScoreResponse>(`${BASE}/readiness/${prepId}`);
  }

  progress(prepId: string): Observable<LearningProgressResponse> {
    return this.api.get<LearningProgressResponse>(`${BASE}/progress/${prepId}`);
  }

  recommendationHistory(prepId: string): Observable<RecommendationHistoryResponse> {
    return this.api.get<RecommendationHistoryResponse>(
      `${BASE}/recommendations/${prepId}/history`
    );
  }

  /** Load full learning dashboard for a preparation workspace. */
  loadDashboard(prepId: string): Observable<LearningDashboardBundle> {
    return forkJoin({
      prep: this.prepApi.getPrep(prepId),
      readiness: this.readinessScore(prepId).pipe(catchError(() => of(null))),
      progress: this.progress(prepId).pipe(catchError(() => of(null))),
      plan: this.getPlan(prepId).pipe(catchError(() => of(null))),
      gapResponse: this.skillGaps(prepId).pipe(catchError(() => of(null))),
      practices: this.practiceApi.listByPrep(prepId).pipe(catchError(() => of([]))),
      mocks: this.mockApi.historyByPrep(prepId).pipe(catchError(() => of([]))),
      recHistory: this.recommendationHistory(prepId).pipe(catchError(() => of(null))),
    }).pipe(
      map(
        ({
          prep,
          readiness,
          progress,
          plan,
          gapResponse,
          practices,
          mocks,
          recHistory,
        }) => {
          const gaps = normalizeGaps(gapResponse);
          const overview = buildOverview(readiness, progress, plan, practices, mocks);
          const recommendations = buildRecommendations(plan, gaps, overview, readiness);
          const events = eventsOf(progress);
          return {
            prep,
            readiness,
            progress,
            plan,
            gaps,
            gapResponse,
            practices,
            mocks,
            recommendationsHistory:
              recHistory?.recommendations || recHistory?.items || [],
            overview,
            recommendations,
            charts: {
              readinessBreakdown: readinessBreakdownPoints(readiness),
              readinessTrend: readinessTrendFromEvents(events, overview.readinessScore),
              practiceScores: practiceScoreTrend(practices),
              mockScores: mockScoreTrend(mocks),
              completion: [
                { label: 'Learning', value: overview.learningProgressPct },
                { label: 'Practice', value: overview.practiceCompletionPct },
                { label: 'Mocks', value: overview.mockCompletionPct },
              ],
            },
            events,
          };
        }
      )
    );
  }
}
