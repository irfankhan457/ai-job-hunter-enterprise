import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import { InterviewMockApiService } from './interview-mock-api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';

describe('InterviewMockApiService', () => {
  let service: InterviewMockApiService;
  let api: jasmine.SpyObj<ApiService>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;

  beforeEach(() => {
    api = jasmine.createSpyObj<ApiService>('ApiService', ['get', 'post']);
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', ['listPrepRows']);
    prepApi.listPrepRows.and.returnValue(
      of([
        {
          id: 'prep-1',
          name: 'SWE @ Acme',
          company: 'Acme',
          role: 'SWE',
          status: 'READY',
          readiness: 40,
          lastUpdated: null,
          profileId: 'p',
          jobId: 'j',
        },
      ])
    );
    api.get.and.returnValue(
      of([
        {
          id: 's1',
          prepId: 'prep-1',
          mode: 'QUICK',
          status: 'COMPLETED',
          overallScore: 75,
          createdAt: '2026-01-01T00:00:00Z',
          completedAt: '2026-01-01T00:30:00Z',
        },
      ])
    );
    api.post.and.returnValue(
      of({ id: 's2', prepId: 'prep-1', status: 'READY', mode: 'STANDARD', items: [] })
    );

    TestBed.configureTestingModule({
      providers: [
        InterviewMockApiService,
        { provide: ApiService, useValue: api },
        { provide: InterviewPrepApiService, useValue: prepApi },
      ],
    });
    service = TestBed.inject(InterviewMockApiService);
  });

  it('creates session via REST', () => {
    service.createSession({ prepId: 'prep-1', mode: 'QUICK' }).subscribe();
    expect(api.post).toHaveBeenCalledWith('/api/v1/interview-intelligence/mock/sessions', {
      prepId: 'prep-1',
      mode: 'QUICK',
    });
  });

  it('loads dashboard aggregates', (done) => {
    service.loadDashboard().subscribe((data) => {
      expect(data.prepStats.length).toBe(1);
      expect(data.prepStats[0].bestScore).toBe(75);
      expect(data.historyRows.length).toBe(1);
      done();
    });
  });
});
