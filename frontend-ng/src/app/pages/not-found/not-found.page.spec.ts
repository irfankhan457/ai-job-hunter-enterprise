import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { NotFoundPage } from './not-found.page';

describe('NotFoundPage', () => {
  let fixture: ComponentFixture<NotFoundPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NotFoundPage, NoopAnimationsModule],
      providers: [provideRouter([])],
    }).compileComponents();
    fixture = TestBed.createComponent(NotFoundPage);
    fixture.detectChanges();
  });

  it('should render 404 messaging and navigation', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('404');
    expect(el.textContent).toContain('Page not found');
    expect(el.querySelector('a[href="/"]') || el.querySelector('a[routerlink="/"]')).toBeTruthy();
  });

  it('should expose main landmark for accessibility', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('main[role="main"], main')).toBeTruthy();
  });
});
