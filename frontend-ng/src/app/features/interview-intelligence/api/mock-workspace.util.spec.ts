import {
  buildPrepMockStats,
  defaultQuestionCount,
  formatCountdown,
  formatDuration,
  recommendationsFromSummary,
  scoreTrend,
  toHistoryRows,
} from './mock-workspace.util';
import { MockSessionResponse } from './models/interview-intelligence.models';
import { PrepListRow } from './prep-metadata.util';

describe('mock-workspace.util', () => {
  const prep = (id: string): PrepListRow => ({
    id,
    name: 'SWE @ Acme',
    company: 'Acme',
    role: 'SWE',
    status: 'READY',
    readiness: 50,
    lastUpdated: null,
    profileId: 'p',
    jobId: 'j',
  });

  const session = (partial: Partial<MockSessionResponse>): MockSessionResponse => ({
    id: partial.id || 's1',
    prepId: partial.prepId || 'prep-1',
    status: partial.status || 'COMPLETED',
    mode: partial.mode || 'STANDARD',
    overallScore: partial.overallScore ?? 70,
    createdAt: partial.createdAt || '2026-01-02T00:00:00Z',
    completedAt: partial.completedAt || '2026-01-02T01:00:00Z',
    ...partial,
  });

  it('formats duration and countdown', () => {
    expect(formatDuration(65)).toBe('1m 5s');
    expect(formatCountdown(75)).toBe('01:15');
  });

  it('defaults question counts by mode', () => {
    expect(defaultQuestionCount('QUICK')).toBe(5);
    expect(defaultQuestionCount('DEEP')).toBe(15);
  });

  it('builds prep mock stats', () => {
    const stats = buildPrepMockStats(
      [prep('prep-1')],
      [
        session({ id: 'a', overallScore: 60, completedAt: '2026-01-01T00:00:00Z' }),
        session({ id: 'b', overallScore: 80, completedAt: '2026-01-03T00:00:00Z' }),
      ]
    );
    expect(stats[0].sessionCount).toBe(2);
    expect(stats[0].bestScore).toBe(80);
    expect(stats[0].lastSessionId).toBe('b');
  });

  it('maps history rows and score trend', () => {
    const sessions = [
      session({ id: 'a', overallScore: 50, completedAt: '2026-01-01T00:00:00Z' }),
      session({ id: 'b', overallScore: 90, completedAt: '2026-01-02T00:00:00Z' }),
    ];
    const labels = new Map([['prep-1', 'My Prep']]);
    const rows = toHistoryRows(sessions, labels);
    expect(rows[0].id).toBe('b');
    expect(rows[0].prepLabel).toBe('My Prep');
    const trend = scoreTrend(sessions);
    expect(trend.map((t) => t.score)).toEqual([50, 90]);
  });

  it('builds recommendations from summary', () => {
    const recs = recommendationsFromSummary({
      averageScore: 55,
      weakestTopics: ['concurrency'],
      strongestTopics: ['communication'],
    });
    expect(recs.some((r) => r.includes('concurrency'))).toBeTrue();
  });
});
