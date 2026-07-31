import {
  buildOverview,
  buildRecommendations,
  classifyGap,
  isItemDone,
  itemMinutes,
  practiceScoreTrend,
  technologyGroupOf,
} from './learning-dashboard.util';

describe('learning-dashboard.util', () => {
  it('classifies HIGH gaps as weak or missing', () => {
    const missing = classifyGap({
      topic: 'thread safety',
      severity: 'HIGH',
      frequency: 3,
      sources: ['PRACTICE_MISSING'],
      evidence: ['locks'],
    });
    expect(missing.bucket).toBe('MISSING');
    expect(technologyGroupOf('Java concurrency')).toContain('Java');
  });

  it('computes overview metrics', () => {
    const overview = buildOverview(
      { overallScore: 72, formulaVersion: 'v1' },
      {
        readinessScore: 72,
        practiceCount: 4,
        questionCount: 10,
        preparedCount: 3,
        mockCompletedCount: 1,
        learningItemCount: 5,
        learningDoneCount: 2,
        learningCompletionPct: 40,
      },
      {
        planVersion: 1,
        totalItems: 5,
        doneItems: 2,
        items: [],
      },
      [
        { id: '1', questionId: 'q', workspaceId: 'w', overallScore: 80 },
        { id: '2', questionId: 'q2', workspaceId: 'w', overallScore: 60 },
      ],
      [
        { id: 'm1', prepId: 'p', status: 'COMPLETED', overallScore: 70 },
        { id: 'm2', prepId: 'p', status: 'CANCELLED', overallScore: null },
      ]
    );
    expect(overview.readinessScore).toBe(72);
    expect(overview.learningProgressPct).toBe(40);
    expect(overview.averagePracticeScore).toBe(70);
    expect(overview.averageMockScore).toBe(70);
    expect(overview.mockCompletedCount).toBe(1);
  });

  it('builds recommendations and plan helpers', () => {
    const gaps = [
      classifyGap({ topic: 'Kafka', severity: 'HIGH', frequency: 2, sources: ['MOCK'] }),
    ];
    const overview = buildOverview(null, null, null, [], []);
    const recs = buildRecommendations(
      {
        planVersion: 1,
        totalItems: 1,
        items: [
          {
            id: 'i1',
            topic: 'Kafka basics',
            status: 'TODO',
            priority: 1,
            estMinutes: 30,
          },
        ],
        roadmapSummary: 'Focus on streaming',
      },
      gaps,
      overview,
      null
    );
    expect(recs.nextPracticeTopics[0]).toBe('Kafka basics');
    expect(itemMinutes({ id: 'x', topic: 't', status: 'TODO', estMinutes: 15 })).toBe(15);
    expect(isItemDone({ id: 'x', topic: 't', status: 'DONE' })).toBeTrue();
    expect(practiceScoreTrend([{ id: '1', questionId: 'q', workspaceId: 'w', overallScore: 55 }]).length).toBe(
      1
    );
  });
});
