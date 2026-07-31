import { MockSessionResponse, MockSessionSummaryDto } from './models/interview-intelligence.models';
import { PrepListRow } from './prep-metadata.util';

export interface PrepMockStats {
  prep: PrepListRow;
  sessionCount: number;
  bestScore: number | null;
  lastAttempt: string | null;
  lastStatus: string | null;
  lastSessionId: string | null;
}

export interface MockHistoryRow {
  id: string;
  prepId: string;
  prepLabel: string;
  mode: string;
  status: string;
  overallScore: number | null;
  averageScore: number | null;
  questionCount: number;
  answeredCount: number;
  totalTimeSec: number | null;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string | null;
}

export function formatDuration(totalSec: number | null | undefined): string {
  if (totalSec == null || totalSec < 0) {
    return '—';
  }
  const s = Math.floor(totalSec);
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const sec = s % 60;
  if (h > 0) {
    return `${h}h ${m}m`;
  }
  if (m > 0) {
    return `${m}m ${sec}s`;
  }
  return `${sec}s`;
}

export function formatCountdown(sec: number): string {
  const s = Math.max(0, Math.floor(sec));
  const m = Math.floor(s / 60);
  const r = s % 60;
  return `${String(m).padStart(2, '0')}:${String(r).padStart(2, '0')}`;
}

export function buildPrepMockStats(
  preps: PrepListRow[],
  sessions: MockSessionResponse[]
): PrepMockStats[] {
  return preps.map((prep) => {
    const mine = sessions
      .filter((s) => s.prepId === prep.id)
      .slice()
      .sort((a, b) => {
        const ta = a.completedAt || a.updatedAt || a.createdAt || '';
        const tb = b.completedAt || b.updatedAt || b.createdAt || '';
        return tb.localeCompare(ta);
      });
    const scored = mine
      .map((s) => s.overallScore ?? s.summary?.averageScore ?? null)
      .filter((n): n is number => typeof n === 'number');
    const bestScore = scored.length ? Math.max(...scored) : null;
    const last = mine[0] || null;
    return {
      prep,
      sessionCount: mine.length,
      bestScore,
      lastAttempt: last?.completedAt || last?.updatedAt || last?.createdAt || null,
      lastStatus: last?.status || null,
      lastSessionId: last?.id || null,
    };
  });
}

export function toHistoryRows(
  sessions: MockSessionResponse[],
  prepLabels: Map<string, string>
): MockHistoryRow[] {
  return sessions
    .slice()
    .sort((a, b) => {
      const ta = a.completedAt || a.createdAt || '';
      const tb = b.completedAt || b.createdAt || '';
      return tb.localeCompare(ta);
    })
    .map((s) => ({
      id: s.id,
      prepId: s.prepId,
      prepLabel: prepLabels.get(s.prepId) || `Prep ${s.prepId.slice(0, 8)}…`,
      mode: s.mode || '—',
      status: s.status,
      overallScore: s.overallScore ?? s.summary?.averageScore ?? null,
      averageScore: s.summary?.averageScore ?? s.overallScore ?? null,
      questionCount: s.questionCount ?? s.items?.length ?? 0,
      answeredCount: s.answeredCount ?? 0,
      totalTimeSec: s.totalTimeSec ?? s.summary?.totalTimeSec ?? null,
      startedAt: s.startedAt ?? null,
      completedAt: s.completedAt ?? null,
      createdAt: s.createdAt ?? null,
    }));
}

export function scoreTrend(sessions: MockSessionResponse[]): Array<{ id: string; score: number; at: string }> {
  return sessions
    .filter((s) => (s.overallScore ?? s.summary?.averageScore) != null)
    .map((s) => ({
      id: s.id,
      score: (s.overallScore ?? s.summary?.averageScore) as number,
      at: s.completedAt || s.updatedAt || s.createdAt || '',
    }))
    .sort((a, b) => a.at.localeCompare(b.at));
}

export function recommendationsFromSummary(summary: MockSessionSummaryDto | null | undefined): string[] {
  if (!summary) {
    return ['Complete a mock session to receive recommendations.'];
  }
  const recs: string[] = [];
  if (summary.interviewSummary) {
    recs.push(summary.interviewSummary);
  }
  if (summary.weakestTopics?.length) {
    recs.push(`Focus practice on: ${summary.weakestTopics.slice(0, 5).join(', ')}.`);
  }
  if (summary.strongestTopics?.length) {
    recs.push(`Leverage strengths in: ${summary.strongestTopics.slice(0, 5).join(', ')}.`);
  }
  const avg = summary.averageScore;
  if (typeof avg === 'number') {
    if (avg < 60) {
      recs.push('Revisit model answers and re-run a QUICK mock after targeted practice.');
    } else if (avg < 80) {
      recs.push('Aim for deeper structure and concrete examples on medium/hard items.');
    } else {
      recs.push('Strong performance — try DEEP mode or a tighter time limit next.');
    }
  }
  return recs.length ? recs : ['Review per-question scores and iterate on weak topics.'];
}

export function defaultQuestionCount(mode: string): number {
  switch (mode) {
    case 'QUICK':
      return 5;
    case 'DEEP':
      return 15;
    default:
      return 10;
  }
}

export function defaultTimeLimit(mode: string): number {
  switch (mode) {
    case 'QUICK':
      return 90;
    case 'DEEP':
      return 180;
    default:
      return 120;
  }
}
