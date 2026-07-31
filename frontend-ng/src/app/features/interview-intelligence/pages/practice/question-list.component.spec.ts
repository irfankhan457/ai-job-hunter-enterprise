import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { PracticeQuestionRow } from '../../api/practice-workspace.util';
import { QuestionListComponent } from './question-list.component';

describe('QuestionListComponent', () => {
  let fixture: ComponentFixture<QuestionListComponent>;

  const rows: PracticeQuestionRow[] = [
    {
      id: 'q1',
      workspaceId: 'w',
      category: 'TECHNOLOGY',
      difficulty: 'HARD',
      technology: 'Java',
      title: 'Locks',
      body: 'Explain locks',
      tags: ['Java'],
      enriched: true,
      answerStatus: 'UNANSWERED',
      latestScore: null,
      rankOrder: 1,
    },
    {
      id: 'q2',
      workspaceId: 'w',
      category: 'BEHAVIORAL',
      difficulty: 'EASY',
      technology: '—',
      title: 'Conflict',
      body: 'Tell me about conflict',
      tags: [],
      enriched: false,
      answerStatus: 'EVALUATED',
      latestScore: 90,
      rankOrder: 2,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [QuestionListComponent, NoopAnimationsModule],
    }).compileComponents();
    fixture = TestBed.createComponent(QuestionListComponent);
    fixture.componentInstance.rows = rows;
    fixture.detectChanges();
  });

  it('should create and show rows', () => {
    expect(fixture.componentInstance.filtered().length).toBe(2);
  });

  it('should filter by category', () => {
    fixture.componentInstance.category.set('BEHAVIORAL');
    expect(fixture.componentInstance.filtered().length).toBe(1);
    expect(fixture.componentInstance.filtered()[0].id).toBe('q2');
  });

  it('should filter by search', () => {
    fixture.componentInstance.search.set('lock');
    expect(fixture.componentInstance.filtered().map((r) => r.id)).toEqual(['q1']);
  });
});
