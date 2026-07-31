import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { InterviewLearningApiService } from '../../api/interview-learning-api.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { ToastService } from '../../../../core/toast.service';
import { LearningDashboardPage } from './learning-dashboard.page';

describe('LearningDashboardPage', () => {
  let fixture: ComponentFixture<LearningDashboardPage>;
  let learningApi: jasmine.SpyObj<InterviewLearningApiService>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;

  beforeEach(async () => {
    learningApi = jasmine.createSpyObj<InterviewLearningApiService>(
      'InterviewLearningApiService',
      ['loadDashboard', 'updateItem', 'generatePlan', 'refreshPlan']
    );
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', [
      'listPrepRows',
    ]);
    prepApi.listPrepRows.and.returnValue(
      of([
        {
          id: 'prep-1',
          name: 'SWE @ Acme',
          company: 'Acme',
          role: 'SWE',
          status: 'READY',
          readiness: 60,
          lastUpdated: null,
          profileId: 'p',
          jobId: 'j',
        },
      ])
    );
    learningApi.loadDashboard.and.returnValue(
      of({
        prep: {
          id: 'prep-1',
          profileId: 'p',
          jobId: 'j',
          status: 'READY',
          jobTitle: 'SWE',
          jobCompany: 'Acme',
        },
        readiness: { overallScore: 66, formulaVersion: 'v1', breakdown: {} },
        progress: null,
        plan: { planVersion: 1, totalItems: 0, items: [] },
        gaps: [],
        gapResponse: null,
        practices: [],
        mocks: [],
        recommendationsHistory: [],
        overview: {
          readinessScore: 66,
          learningProgressPct: 0,
          practiceCompletionPct: 0,
          mockCompletionPct: 0,
          averagePracticeScore: null,
          averageMockScore: null,
          practiceCount: 0,
          mockCompletedCount: 0,
          learningDone: 0,
          learningTotal: 0,
          questionCount: 0,
          preparedCount: 0,
        },
        recommendations: {
          nextPracticeTopics: [],
          nextMockAdvice: 'Try a mock',
          readinessAdvice: 'Keep going',
          roadmapSummary: null,
        },
        charts: {
          readinessBreakdown: [],
          readinessTrend: [{ label: 'Now', value: 66 }],
          practiceScores: [],
          mockScores: [],
          completion: [],
        },
        events: [],
      })
    );

    await TestBed.configureTestingModule({
      imports: [LearningDashboardPage, NoopAnimationsModule],
      providers: [
        provideRouter([{ path: '**', component: LearningDashboardPage }]),
        { provide: InterviewLearningApiService, useValue: learningApi },
        { provide: InterviewPrepApiService, useValue: prepApi },
        {
          provide: ToastService,
          useValue: { success: () => undefined, error: () => undefined, info: () => undefined },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LearningDashboardPage);
    fixture.detectChanges();
  });

  it('loads preparations and dashboard', () => {
    expect(prepApi.listPrepRows).toHaveBeenCalled();
    expect(learningApi.loadDashboard).toHaveBeenCalledWith('prep-1');
    expect(fixture.componentInstance.bundle()?.overview.readinessScore).toBe(66);
  });
});
