import {
  answerStatusOf,
  buildQuestionRows,
  progressSummary,
  questionTitle,
  technologyOf,
} from './practice-workspace.util';
import {
  PracticeEvaluationResponse,
  QuestionEnrichmentResponse,
  QuestionResponse,
} from './models/interview-intelligence.models';

describe('practice-workspace.util', () => {
  const q = (id: string, body: string, extra: Partial<QuestionResponse> = {}): QuestionResponse => ({
    id,
    workspaceId: 'w',
    body,
    category: 'TECHNOLOGY',
    difficulty: 'MEDIUM',
    tags: ['Java', 'Spring'],
    rankOrder: 1,
    ...extra,
  });

  it('truncates question title', () => {
    expect(questionTitle('Short')).toBe('Short');
    expect(questionTitle('x'.repeat(120)).endsWith('…')).toBeTrue();
  });

  it('picks technology from catalog tags', () => {
    expect(technologyOf(q('1', 'body'), ['spring', 'kafka'])).toBe('Spring');
  });

  it('derives answer status', () => {
    expect(answerStatusOf(null, true)).toBe('DRAFT');
    expect(answerStatusOf(null, false)).toBe('UNANSWERED');
    expect(
      answerStatusOf({ id: 'p', questionId: '1', workspaceId: 'w', answerText: 'a' }, false)
    ).toBe('SUBMITTED');
    expect(
      answerStatusOf(
        { id: 'p', questionId: '1', workspaceId: 'w', answerText: 'a', overallScore: 80 },
        false
      )
    ).toBe('EVALUATED');
  });

  it('builds rows with enrichment and progress', () => {
    const questions = [q('q1', 'Explain Java concurrency'), q('q2', 'Design a cache', { rankOrder: 2 })];
    const enrichments: QuestionEnrichmentResponse[] = [
      {
        id: 'e1',
        questionId: 'q1',
        workspaceId: 'w',
        improvedWording: 'Explain concurrency carefully',
      },
    ];
    const practices: PracticeEvaluationResponse[] = [
      {
        id: 'p1',
        questionId: 'q1',
        workspaceId: 'w',
        answerText: 'locks…',
        overallScore: 70,
      },
    ];
    const rows = buildQuestionRows(questions, enrichments, practices, new Set(['q2']), ['Java']);
    expect(rows[0].enriched).toBeTrue();
    expect(rows[0].answerStatus).toBe('EVALUATED');
    expect(rows[1].answerStatus).toBe('DRAFT');
    const progress = progressSummary(rows);
    expect(progress.total).toBe(2);
    expect(progress.answered).toBe(1);
    expect(progress.remaining).toBe(1);
    expect(progress.averageScore).toBe(70);
  });
});
