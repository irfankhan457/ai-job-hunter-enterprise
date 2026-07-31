import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { ConfirmDialogService } from '../../shared/confirm-dialog.service';
import { ToastService } from '../../../../core/toast.service';
import { PreparationsListPage } from './preparations-list.page';

describe('PreparationsListPage', () => {
  let fixture: ComponentFixture<PreparationsListPage>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;

  beforeEach(async () => {
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', [
      'listPrepRows',
      'archivePrep',
    ]);
    prepApi.listPrepRows.and.returnValue(
      of([
        {
          id: '1',
          name: 'SWE @ Acme',
          company: 'Acme',
          role: 'SWE',
          status: 'READY',
          readiness: 55,
          lastUpdated: '2026-07-01T00:00:00Z',
          profileId: 'p',
          jobId: 'j',
        },
      ])
    );

    await TestBed.configureTestingModule({
      imports: [PreparationsListPage, NoopAnimationsModule],
      providers: [
        provideRouter([]),
        { provide: InterviewPrepApiService, useValue: prepApi },
        { provide: ConfirmDialogService, useValue: { open: () => of(false) } },
        { provide: ToastService, useValue: { success: () => undefined, error: () => undefined } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PreparationsListPage);
    fixture.detectChanges();
  });

  it('should create and load rows', () => {
    expect(fixture.componentInstance).toBeTruthy();
    expect(prepApi.listPrepRows).toHaveBeenCalled();
    expect(fixture.componentInstance.rows().length).toBe(1);
  });

  it('should filter by search text', () => {
    fixture.componentInstance.searchCtrl.setValue('acme');
    fixture.componentInstance.search.set('acme');
    expect(fixture.componentInstance.filtered().length).toBe(1);
    fixture.componentInstance.search.set('zzz');
    expect(fixture.componentInstance.filtered().length).toBe(0);
  });
});
