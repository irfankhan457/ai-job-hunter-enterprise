import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, ActivatedRoute } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { InterviewPracticeApiService } from '../../api/interview-practice-api.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { ConfirmDialogService } from '../../shared/confirm-dialog.service';
import { ToastService } from '../../../../core/toast.service';
import { PreparationDetailPage } from './preparation-detail.page';

describe('PreparationDetailPage', () => {
  let fixture: ComponentFixture<PreparationDetailPage>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;

  beforeEach(async () => {
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', [
      'getPrep',
      'getProgress',
      'updateMetadata',
      'archivePrep',
    ]);
    prepApi.getPrep.and.returnValue(
      of({
        id: 'prep-1',
        profileId: 'p',
        jobId: 'j',
        status: 'READY',
        readinessScore: 70,
        jobTitle: 'SWE',
        jobCompany: 'Acme',
        profileDisplayName: 'Ada',
        companyContext: { name: 'Acme', notes: 'priority:MEDIUM\nHi' },
        interviewMeta: { type: 'VIDEO', scheduledAt: null },
      })
    );
    prepApi.getProgress.and.returnValue(
      of({
        workspaceId: 'prep-1',
        status: 'READY',
        readinessScore: 70,
        questionCount: 5,
        preparedQuestionCount: 2,
        learningItemCount: 4,
        learningItemsDone: 1,
        mockSessionCount: 1,
        mocksCompleted: 0,
      })
    );

    await TestBed.configureTestingModule({
      imports: [PreparationDetailPage, NoopAnimationsModule],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => 'prep-1' } } },
        },
        { provide: InterviewPrepApiService, useValue: prepApi },
        {
          provide: InterviewPracticeApiService,
          useValue: { listByPrep: () => of([{ id: 'a' }, { id: 'b' }]) },
        },
        { provide: ConfirmDialogService, useValue: { open: () => of(false) } },
        {
          provide: ToastService,
          useValue: { success: () => undefined, error: () => undefined, info: () => undefined },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PreparationDetailPage);
    fixture.detectChanges();
  });

  it('should create and load preparation', () => {
    expect(fixture.componentInstance).toBeTruthy();
    expect(prepApi.getPrep).toHaveBeenCalledWith('prep-1');
    expect(fixture.componentInstance.prep()?.jobTitle).toBe('SWE');
  });

  it('should load practice count from practice API', () => {
    expect(fixture.componentInstance.practiceCount()).toBe(2);
  });
});
