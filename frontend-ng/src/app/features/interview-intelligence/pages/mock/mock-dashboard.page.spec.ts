import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { InterviewMockApiService } from '../../api/interview-mock-api.service';
import { MockDashboardPage } from './mock-dashboard.page';

describe('MockDashboardPage', () => {
  let fixture: ComponentFixture<MockDashboardPage>;
  let mockApi: jasmine.SpyObj<InterviewMockApiService>;

  beforeEach(async () => {
    mockApi = jasmine.createSpyObj<InterviewMockApiService>('InterviewMockApiService', [
      'loadDashboard',
    ]);
    mockApi.loadDashboard.and.returnValue(
      of({
        prepStats: [
          {
            prep: {
              id: 'p1',
              name: 'SWE @ Acme',
              company: 'Acme',
              role: 'SWE',
              status: 'READY',
              readiness: 50,
              lastUpdated: null,
              profileId: 'pr',
              jobId: 'j',
            },
            sessionCount: 1,
            bestScore: 80,
            lastAttempt: '2026-01-01T00:00:00Z',
            lastStatus: 'COMPLETED',
            lastSessionId: 's1',
          },
        ],
        recentSessions: [],
        historyRows: [],
      })
    );

    await TestBed.configureTestingModule({
      imports: [MockDashboardPage, NoopAnimationsModule],
      providers: [provideRouter([]), { provide: InterviewMockApiService, useValue: mockApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(MockDashboardPage);
    fixture.detectChanges();
  });

  it('loads prep stats', () => {
    expect(mockApi.loadDashboard).toHaveBeenCalled();
    expect(fixture.componentInstance.prepStats().length).toBe(1);
    expect(fixture.componentInstance.prepStats()[0].bestScore).toBe(80);
  });
});
