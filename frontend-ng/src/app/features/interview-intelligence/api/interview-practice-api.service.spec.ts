import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import { InterviewPracticeApiService } from './interview-practice-api.service';
import { InterviewQuestionsApiService } from './interview-questions-api.service';
import { PracticeDraftService } from './practice-draft.service';

describe('InterviewPracticeApiService', () => {
  let service: InterviewPracticeApiService;
  let api: jasmine.SpyObj<ApiService>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;
  let questionsApi: jasmine.SpyObj<InterviewQuestionsApiService>;

  beforeEach(() => {
    api = jasmine.createSpyObj<ApiService>('ApiService', ['get', 'post']);
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', ['getPrep']);
    questionsApi = jasmine.createSpyObj<InterviewQuestionsApiService>(
      'InterviewQuestionsApiService',
      ['listByPrep', 'listEnriched', 'listModelAnswers', 'listTechnologies']
    );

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
    questionsApi.listByPrep.and.returnValue(
      of([
        {
          id: 'q1',
          workspaceId: 'prep-1',
          body: 'What is a lock?',
          category: 'TECHNOLOGY',
          difficulty: 'EASY',
          tags: ['Java'],
          rankOrder: 1,
        },
      ])
    );
    questionsApi.listEnriched.and.returnValue(of([]));
    questionsApi.listModelAnswers.and.returnValue(of([]));
    questionsApi.listTechnologies.and.returnValue(of(['Java']));
    api.get.and.returnValue(of([]));
    api.post.and.returnValue(
      of({
        id: 'pr1',
        questionId: 'q1',
        workspaceId: 'prep-1',
        answerText: 'A lock…',
        overallScore: 88,
      })
    );

    TestBed.configureTestingModule({
      providers: [
        InterviewPracticeApiService,
        { provide: ApiService, useValue: api },
        { provide: InterviewPrepApiService, useValue: prepApi },
        { provide: InterviewQuestionsApiService, useValue: questionsApi },
        PracticeDraftService,
      ],
    });
    service = TestBed.inject(InterviewPracticeApiService);
  });

  it('submits practice answer via REST', () => {
    service.submit('prep-1', 'q1', { answerText: 'A lock…', evaluate: true }).subscribe();
    expect(api.post).toHaveBeenCalledWith(
      '/api/v1/interview-intelligence/practice/submit/prep-1/q1',
      { answerText: 'A lock…', evaluate: true }
    );
  });

  it('loads workspace bundle with rows', (done) => {
    service.loadWorkspace('prep-1').subscribe((bundle) => {
      expect(bundle.prep.jobTitle).toBe('SWE');
      expect(bundle.rows.length).toBe(1);
      expect(bundle.rows[0].title).toContain('lock');
      expect(bundle.progress.total).toBe(1);
      done();
    });
  });
});
