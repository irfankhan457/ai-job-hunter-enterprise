import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import { PrepWorkspaceResponse, PrepWorkspaceSummaryResponse } from './models/interview-intelligence.models';

describe('InterviewPrepApiService', () => {
  let service: InterviewPrepApiService;
  let api: jasmine.SpyObj<ApiService>;

  beforeEach(() => {
    api = jasmine.createSpyObj<ApiService>('ApiService', ['get', 'post', 'put', 'delete']);
    api.get.and.returnValue(of([]));
    api.post.and.returnValue(of({} as never));
    api.put.and.returnValue(of({} as never));
    api.delete.and.returnValue(of(void 0));

    TestBed.configureTestingModule({
      providers: [InterviewPrepApiService, { provide: ApiService, useValue: api }],
    });
    service = TestBed.inject(InterviewPrepApiService);
  });

  it('should list prep workspaces via REST path', () => {
    service.listPrep().subscribe();
    expect(api.get).toHaveBeenCalledWith('/api/v1/interview-intelligence/prep');
  });

  it('should list with pagination query', () => {
    service.listPrep(0, 50).subscribe();
    expect(api.get).toHaveBeenCalledWith('/api/v1/interview-intelligence/prep?page=0&size=50');
  });

  it('should create prep via POST', () => {
    const body = { profileId: 'p', jobId: 'j' };
    service.createPrep(body).subscribe();
    expect(api.post).toHaveBeenCalledWith('/api/v1/interview-intelligence/prep', body);
  });

  it('should archive via DELETE', () => {
    service.archivePrep('prep-1').subscribe();
    expect(api.delete).toHaveBeenCalledWith('/api/v1/interview-intelligence/prep/prep-1');
  });

  it('should enrich list rows from detail', (done) => {
    const summary: PrepWorkspaceSummaryResponse = {
      id: 'prep-1',
      profileId: 'p',
      jobId: 'j',
      status: 'READY',
      readinessScore: 10,
      updatedAt: '2026-01-01T00:00:00Z',
    };
    const detail: PrepWorkspaceResponse = {
      ...summary,
      jobTitle: 'Engineer',
      jobCompany: 'Acme',
      profileDisplayName: 'Ada',
    };
    api.get.and.callFake(<T>(path: string) => {
      if (path.includes('/prep?') || path.endsWith('/prep')) {
        return of([summary]) as unknown as import('rxjs').Observable<T>;
      }
      if (path.endsWith('/prep/prep-1')) {
        return of(detail) as unknown as import('rxjs').Observable<T>;
      }
      return throwError(() => new Error('unexpected ' + path)) as unknown as import('rxjs').Observable<T>;
    });

    service.listPrepRows(0, 50).subscribe((rows) => {
      expect(rows.length).toBe(1);
      expect(rows[0].role).toBe('Engineer');
      expect(rows[0].company).toBe('Acme');
      done();
    });
  });
});
