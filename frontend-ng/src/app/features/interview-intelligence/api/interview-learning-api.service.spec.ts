import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import { InterviewLearningApiService } from './interview-learning-api.service';
import { InterviewMockApiService } from './interview-mock-api.service';
import { InterviewPracticeApiService } from './interview-practice-api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';

describe('InterviewLearningApiService', () => {
  let service: InterviewLearningApiService;
  let api: jasmine.SpyObj<ApiService>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;
  let practiceApi: jasmine.SpyObj<InterviewPracticeApiService>;
  let mockApi: jasmine.SpyObj<InterviewMockApiService>;

  beforeEach(() => {
    api = jasmine.createSpyObj<ApiService>('ApiService', ['get', 'post', 'put']);
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', ['getPrep']);
    practiceApi = jasmine.createSpyObj<InterviewPracticeApiService>('InterviewPracticeApiService', [
      'listByPrep',
    ]);
    mockApi = jasmine.createSpyObj<InterviewMockApiService>('InterviewMockApiService', [
      'historyByPrep',
    ]);

    prepApi.getPrep.and.returnValue(
      of({
        id: 'prep-1',
        profileId: 'p',
        jobId: 'j',
        status: 'READY',
        jobTitle: 'SWE',
        jobCompany: 'Acme',
      })
    );
    practiceApi.listByPrep.and.returnValue(
      of([{ id: 'pr1', questionId: 'q1', workspaceId: 'prep-1', overallScore: 75 }])
    );
    mockApi.historyByPrep.and.returnValue(
      of([{ id: 'm1', prepId: 'prep-1', status: 'COMPLETED', overallScore: 80 }])
    );

    api.get.and.callFake(<T>(path: string) => {
      if (path.includes('/readiness/')) {
        return of({
          prepId: 'prep-1',
          overallScore: 70,
          breakdown: { technicalKnowledge: 80, coverage: 60 },
          formulaVersion: 'learning-readiness-1.0.0',
        }) as unknown as import('rxjs').Observable<T>;
      }
      if (path.includes('/progress/')) {
        return of({
          prepId: 'prep-1',
          readinessScore: 70,
          practiceCount: 1,
          questionCount: 5,
          learningItemCount: 2,
          learningDoneCount: 1,
          learningCompletionPct: 50,
          mockCompletedCount: 1,
          recentEvents: [],
        }) as unknown as import('rxjs').Observable<T>;
      }
      if (path.includes('/plan/') && !path.includes('/items/')) {
        return of({
          prepId: 'prep-1',
          planVersion: 1,
          totalItems: 1,
          doneItems: 0,
          items: [{ id: 'i1', topic: 'Locks', status: 'TODO', priority: 1, estMinutes: 20 }],
        }) as unknown as import('rxjs').Observable<T>;
      }
      if (path.includes('/gaps/')) {
        return of({
          prepId: 'prep-1',
          gapCount: 1,
          gaps: [{ topic: 'Locks', severity: 'HIGH', frequency: 2, sources: ['PRACTICE'] }],
        }) as unknown as import('rxjs').Observable<T>;
      }
      if (path.includes('/recommendations/')) {
        return of({ prepId: 'prep-1', recommendations: [] }) as unknown as import('rxjs').Observable<T>;
      }
      return of(null) as unknown as import('rxjs').Observable<T>;
    });
    api.put.and.returnValue(of({ id: 'i1', topic: 'Locks', status: 'DONE' }));
    api.post.and.returnValue(of({ prepId: 'prep-1', planVersion: 2, totalItems: 1, items: [] }));

    TestBed.configureTestingModule({
      providers: [
        InterviewLearningApiService,
        { provide: ApiService, useValue: api },
        { provide: InterviewPrepApiService, useValue: prepApi },
        { provide: InterviewPracticeApiService, useValue: practiceApi },
        { provide: InterviewMockApiService, useValue: mockApi },
      ],
    });
    service = TestBed.inject(InterviewLearningApiService);
  });

  it('updates learning item via REST', () => {
    service.updateItem('prep-1', 'i1', { status: 'DONE' }).subscribe();
    expect(api.put).toHaveBeenCalledWith(
      '/api/v1/interview-intelligence/learning/plan/prep-1/items/i1',
      { status: 'DONE' }
    );
  });

  it('loads dashboard bundle', (done) => {
    service.loadDashboard('prep-1').subscribe((bundle) => {
      expect(bundle.prep.jobTitle).toBe('SWE');
      expect(bundle.overview.readinessScore).toBe(70);
      expect(bundle.gaps.length).toBe(1);
      expect(bundle.charts.completion.length).toBe(3);
      expect(bundle.recommendations.nextPracticeTopics.length).toBeGreaterThan(0);
      done();
    });
  });
});
