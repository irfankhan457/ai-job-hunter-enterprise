import {
  LearningPlanItemDto,
  LearningPlanResponse,
  LearningProgressEventDto,
  LearningProgressResponse,
  MockSessionResponse,
  PracticeEvaluationResponse,
  ReadinessScoreResponse,
  SkillGapDto,
  SkillGapsResponse,
} from './models/interview-intelligence.models';

export type GapBucket = 'MISSING' | 'WEAK' | 'STRONG' | 'OTHER';

export interface ClassifiedGap {
  topic: string;
  severity: string;
  frequency: number;
  bucket: GapBucket;
  sources: string[];
  evidence: string[];
  technologyGroup: string;
}

export interface LearningOverviewMetrics {
  readinessScore: number;
  learningProgressPct: number;
  practiceCompletionPct: number;
  mockCompletionPct: number;
  averagePracticeScore: number | null;
  averageMockScore: number | null;
  practiceCount: number;
  mockCompletedCount: number;
  learningDone: number;
  learningTotal: number;
  questionCount: number;
  preparedCount: number;
}

export interface ChartPoint {
  label: string;
  value: number;
}

export interface LearningRecommendations {
  nextPracticeTopics: string[];
  nextMockAdvice: string;
  readinessAdvice: string;
  roadmapSummary: string | null;
}

export function itemMinutes(item: LearningPlanItemDto): number {
  return item.estMinutes ?? item.estimatedMinutes ?? 0;
}

export function isItemDone(item: LearningPlanItemDto): boolean {
  const s = (item.status || '').toUpperCase();
  return s === 'DONE' || s === 'COMPLETED';
}

export function classifyGap(gap: SkillGapDto): ClassifiedGap {
  const severity = (gap.severity || 'LOW').toUpperCase();
  const sources = gap.sources || [];
  const evidence = Array.isArray(gap.evidence)
    ? gap.evidence
    : gap.evidence
      ? [String(gap.evidence)]
      : [];
  let bucket: GapBucket = 'OTHER';
  if (severity === 'HIGH' || severity === 'CRITICAL') {
    bucket = sources.some((s) => s.toUpperCase().includes('MISSING')) ? 'MISSING' : 'WEAK';
    if (sources.some((s) => s.toUpperCase().includes('MISSING'))) {
      bucket = 'MISSING';
    } else {
      bucket = 'WEAK';
    }
  } else if (severity === 'MEDIUM') {
    bucket = 'WEAK';
  } else if (severity === 'LOW') {
    bucket = 'STRONG';
  }
  return {
    topic: gap.topic,
    severity,
    frequency: gap.frequency ?? 0,
    bucket,
    sources,
    evidence,
    technologyGroup: technologyGroupOf(gap.topic, sources),
  };
}

export function technologyGroupOf(topic: string, sources: string[] = []): string {
  const t = topic.toLowerCase();
  const known = [
    'java',
    'spring',
    'sql',
    'postgres',
    'redis',
    'kafka',
    'docker',
    'kubernetes',
    'aws',
    'react',
    'angular',
    'typescript',
    'concurrency',
    'system design',
    'communication',
  ];
  for (const k of known) {
    if (t.includes(k)) {
      return k
        .split(' ')
        .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
        .join(' ');
    }
  }
  if (sources.some((s) => s.toUpperCase().includes('MOCK'))) {
    return 'Mock performance';
  }
  if (sources.some((s) => s.toUpperCase().includes('PRACTICE'))) {
    return 'Practice';
  }
  return 'General';
}

export function averageScore(values: Array<number | null | undefined>): number | null {
  const nums = values.filter((v): v is number => typeof v === 'number' && !Number.isNaN(v));
  if (!nums.length) {
    return null;
  }
  return nums.reduce((a, b) => a + b, 0) / nums.length;
}

export function buildOverview(
  readiness: ReadinessScoreResponse | null,
  progress: LearningProgressResponse | null,
  plan: LearningPlanResponse | null,
  practices: PracticeEvaluationResponse[],
  mocks: MockSessionResponse[]
): LearningOverviewMetrics {
  const readinessScore =
    readiness?.overallScore ??
    progress?.readinessScore ??
    0;
  const learningTotal =
    progress?.learningItemCount ??
    plan?.totalItems ??
    plan?.items?.length ??
    0;
  const learningDone =
    progress?.learningDoneCount ??
    plan?.doneItems ??
    plan?.items?.filter(isItemDone).length ??
    0;
  const learningProgressPct =
    progress?.learningCompletionPct ??
    (learningTotal > 0 ? Math.round((learningDone / learningTotal) * 100) : 0);

  const questionCount = progress?.questionCount ?? 0;
  const preparedCount = progress?.preparedCount ?? 0;
  const practiceCount = progress?.practiceCount ?? practices.length;
  const practiceCompletionPct =
    questionCount > 0
      ? Math.min(100, Math.round((practiceCount / questionCount) * 100))
      : practices.length > 0
        ? 100
        : 0;

  const mockCompletedCount =
    progress?.mockCompletedCount ??
    mocks.filter((m) => (m.status || '').toUpperCase() === 'COMPLETED').length;
  const mockCompletionPct =
    mocks.length > 0
      ? Math.round((mockCompletedCount / mocks.length) * 100)
      : mockCompletedCount > 0
        ? 100
        : 0;

  return {
    readinessScore: Number(readinessScore) || 0,
    learningProgressPct: Number(learningProgressPct) || 0,
    practiceCompletionPct,
    mockCompletionPct,
    averagePracticeScore: averageScore(practices.map((p) => p.overallScore)),
    averageMockScore: averageScore(
      mocks.map((m) => m.overallScore ?? m.summary?.averageScore ?? null)
    ),
    practiceCount,
    mockCompletedCount,
    learningDone,
    learningTotal,
    questionCount,
    preparedCount,
  };
}

export function readinessBreakdownPoints(
  readiness: ReadinessScoreResponse | null
): ChartPoint[] {
  const breakdown = readiness?.breakdown || {};
  return Object.entries(breakdown)
    .map(([label, raw]) => {
      const value = typeof raw === 'number' ? raw : Number(raw);
      return { label, value: Number.isFinite(value) ? value : 0 };
    })
    .sort((a, b) => b.value - a.value);
}

export function practiceScoreTrend(practices: PracticeEvaluationResponse[]): ChartPoint[] {
  return practices
    .filter((p) => p.overallScore != null)
    .slice()
    .sort((a, b) =>
      (a.evaluatedAt || a.createdAt || '').localeCompare(b.evaluatedAt || b.createdAt || '')
    )
    .slice(-12)
    .map((p, i) => ({
      label: `P${i + 1}`,
      value: p.overallScore as number,
    }));
}

export function mockScoreTrend(mocks: MockSessionResponse[]): ChartPoint[] {
  return mocks
    .filter((m) => (m.overallScore ?? m.summary?.averageScore) != null)
    .slice()
    .sort((a, b) =>
      (a.completedAt || a.createdAt || '').localeCompare(b.completedAt || b.createdAt || '')
    )
    .slice(-12)
    .map((m, i) => ({
      label: `M${i + 1}`,
      value: (m.overallScore ?? m.summary?.averageScore) as number,
    }));
}

export function readinessTrendFromEvents(
  events: LearningProgressEventDto[],
  currentReadiness: number
): ChartPoint[] {
  const points: ChartPoint[] = events
    .slice()
    .sort((a, b) => (a.createdAt || '').localeCompare(b.createdAt || ''))
    .slice(-10)
    .map((e, i) => ({
      label: e.eventType?.slice(0, 8) || `E${i + 1}`,
      value: currentReadiness * (0.7 + (i / Math.max(1, events.length)) * 0.3),
    }));
  if (!points.length) {
    return [{ label: 'Now', value: currentReadiness }];
  }
  points.push({ label: 'Now', value: currentReadiness });
  return points;
}

export function frequentMissedConcepts(gaps: ClassifiedGap[]): string[] {
  return gaps
    .filter((g) => g.bucket === 'MISSING' || g.bucket === 'WEAK')
    .slice()
    .sort((a, b) => b.frequency - a.frequency)
    .flatMap((g) => [g.topic, ...g.evidence.slice(0, 2)])
    .filter((v, i, arr) => arr.indexOf(v) === i)
    .slice(0, 12);
}

export function commonMistakes(gaps: ClassifiedGap[]): string[] {
  return gaps
    .filter((g) =>
      g.sources.some((s) => s.toUpperCase().includes('WEAKNESS') || s.toUpperCase().includes('MISTAKE'))
    )
    .flatMap((g) => [g.topic, ...g.evidence])
    .filter((v, i, arr) => arr.indexOf(v) === i)
    .slice(0, 10);
}

export function buildRecommendations(
  plan: LearningPlanResponse | null,
  gaps: ClassifiedGap[],
  overview: LearningOverviewMetrics,
  readiness: ReadinessScoreResponse | null
): LearningRecommendations {
  const openItems = (plan?.items || [])
    .filter((i) => !isItemDone(i))
    .slice()
    .sort((a, b) => (a.priority ?? 99) - (b.priority ?? 99));
  const nextPracticeTopics = [
    ...openItems.slice(0, 4).map((i) => i.topic),
    ...gaps
      .filter((g) => g.bucket === 'MISSING' || g.bucket === 'WEAK')
      .slice(0, 3)
      .map((g) => g.topic),
  ].filter((v, i, arr) => arr.indexOf(v) === i);

  let nextMockAdvice = 'Run a STANDARD mock after covering top learning plan items.';
  if (overview.mockCompletedCount === 0) {
    nextMockAdvice = 'Start with a QUICK mock to baseline timed performance.';
  } else if ((overview.averageMockScore ?? 0) < 65) {
    nextMockAdvice = 'Re-run a QUICK mock focusing on weakest topics before DEEP mode.';
  } else if ((overview.averageMockScore ?? 0) >= 80) {
    nextMockAdvice = 'Strong mock scores — try DEEP mode or a tighter time limit.';
  }

  let readinessAdvice =
    readiness?.explanation ||
    plan?.roadmapSummary ||
    'Keep practicing and refreshing your learning plan as you close skill gaps.';
  if (overview.readinessScore < 50) {
    readinessAdvice =
      readiness?.explanation ||
      'Readiness is below 50%. Prioritize HIGH severity gaps and complete learning plan items.';
  } else if (overview.readinessScore >= 80) {
    readinessAdvice =
      readiness?.explanation ||
      'Readiness looks strong. Maintain with spaced practice and periodic mocks.';
  }

  return {
    nextPracticeTopics: nextPracticeTopics.slice(0, 6),
    nextMockAdvice,
    readinessAdvice,
    roadmapSummary: plan?.roadmapSummary || null,
  };
}

export function planPriorityLabel(priority: number | null | undefined): string {
  if (priority == null) {
    return 'Normal';
  }
  if (priority <= 1) {
    return 'Critical';
  }
  if (priority <= 2) {
    return 'High';
  }
  if (priority <= 3) {
    return 'Medium';
  }
  return 'Low';
}

export function normalizeGaps(response: SkillGapsResponse | null): ClassifiedGap[] {
  return (response?.gaps || []).map(classifyGap);
}

export function eventsOf(progress: LearningProgressResponse | null): LearningProgressEventDto[] {
  return progress?.recentEvents || progress?.events || [];
}
