import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { InterviewLayoutComponent } from './interview-layout.component';

describe('InterviewLayoutComponent', () => {
  let fixture: ComponentFixture<InterviewLayoutComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InterviewLayoutComponent, NoopAnimationsModule],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(InterviewLayoutComponent);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render navigation items and skip link', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.ii-skip-link')?.textContent).toContain('Skip to content');
    expect(el.textContent).toContain('Overview');
    expect(el.textContent).toContain('Preparations');
    expect(el.textContent).toContain('Practice');
    expect(el.textContent).toContain('Mock interview');
    expect(el.textContent).toContain('Learning');
  });

  it('should expose main content focus target', () => {
    const el = fixture.nativeElement as HTMLElement;
    const main = el.querySelector('#ii-main-content') as HTMLElement | null;
    expect(main).toBeTruthy();
    expect(main?.getAttribute('tabindex')).toBe('-1');
  });

  it('should track breadcrumb items stably', () => {
    const key = fixture.componentInstance.trackCrumb(0, { label: 'List', path: '/app/preparations' });
    expect(key).toContain('List');
  });
});
