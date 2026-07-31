import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { PracticePrepPickerPage } from './practice-prep-picker.page';

describe('PracticePrepPickerPage', () => {
  let fixture: ComponentFixture<PracticePrepPickerPage>;
  let prepApi: jasmine.SpyObj<InterviewPrepApiService>;

  beforeEach(async () => {
    prepApi = jasmine.createSpyObj<InterviewPrepApiService>('InterviewPrepApiService', ['listPrepRows']);
    prepApi.listPrepRows.and.returnValue(
      of([
        {
          id: '1',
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

    await TestBed.configureTestingModule({
      imports: [PracticePrepPickerPage, NoopAnimationsModule],
      providers: [provideRouter([]), { provide: InterviewPrepApiService, useValue: prepApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(PracticePrepPickerPage);
    fixture.detectChanges();
  });

  it('should load preparation rows', () => {
    expect(prepApi.listPrepRows).toHaveBeenCalled();
    expect(fixture.componentInstance.rows().length).toBe(1);
  });
});
