import {
  ModelAnswerResponse,
  PracticeEvaluationResponse,
  QuestionEnrichmentResponse,
  QuestionResponse,
} from './models/interview-intelligence.models';

export type AnswerStatus = 'UNANSWERED' | 'DRAFT' | 'SUBMITTED' | 'EVALUATED';

export interface PracticeQuestionRow {
  id: string;
  workspaceId: string;
  category: string;
  difficulty: string;
  technology: string;
  title: string;
  body: string;
  tags: string[];
  enriched: boolean;
  answerStatus: AnswerStatus;
  latestScore: number | null;
  rankOrder: number;
}

export interface PracticeProgressSummary {
  total: number;
  answered: number;
  remaining: number;
  averageScore: number | null;
  percentComplete: number;
}

export function questionTitle(body: string, max = 96): string {
  const t = (body || '').replace(/\s+/g, ' ').trim();
  if (!t) {
    return 'Untitled question';
  }
  return t.length > max ? `${t.slice(0, max)}…` : t;
}

export function technologyOf(q: QuestionResponse, techCatalog: string[] = []): string {
  const tags = (q.tags || []).map((t) => t.trim()).filter(Boolean);
  if (!tags.length) {
    return q.category === 'TECHNOLOGY' ? 'Technology' : '—';
  }
  const catalog = new Set(techCatalog.map((t) => t.toLowerCase()));
  const match = tags.find((t) => catalog.has(t.toLowerCase()));
  return match || tags[0];
}

export function latestPracticeForQuestion(
  practices: PracticeEvaluationResponse[],
  questionId: string
): PracticeEvaluationResponse | null {
  const list = practices
    .filter((p) => p.questionId === questionId)
    .slice()
    .sort((a, b) => {
      const ta = a.evaluatedAt || a.updatedAt || a.createdAt || '';
      const tb = b.evaluatedAt || b.updatedAt || b.createdAt || '';
      return tb.localeCompare(ta);
    });
  return list[0] || null;
}

export function answerStatusOf(
  practice: PracticeEvaluationResponse | null,
  hasDraft: boolean
): AnswerStatus {
  if (practice && practice.overallScore != null) {
    return 'EVALUATED';
  }
  if (practice && practice.answerText) {
    return 'SUBMITTED';
  }
  if (hasDraft) {
    return 'DRAFT';
  }
  return 'UNANSWERED';
}

export function buildQuestionRows(
  questions: QuestionResponse[],
  enrichments: QuestionEnrichmentResponse[],
  practices: PracticeEvaluationResponse[],
  draftQuestionIds: Set<string>,
  techCatalog: string[] = []
): PracticeQuestionRow[] {
  const enrichedIds = new Set(enrichments.map((e) => e.questionId));
  return questions
    .filter((q) => !q.hidden)
    .map((q) => {
      const latest = latestPracticeForQuestion(practices, q.id);
      const status = answerStatusOf(latest, draftQuestionIds.has(q.id));
      return {
        id: q.id,
        workspaceId: q.workspaceId,
        category: q.category || '—',
        difficulty: q.difficulty || '—',
        technology: technologyOf(q, techCatalog),
        title: questionTitle(q.body),
        body: q.body,
        tags: q.tags || [],
        enriched: enrichedIds.has(q.id),
        answerStatus: status,
        latestScore: latest?.overallScore ?? null,
        rankOrder: q.rankOrder ?? 0,
      };
    })
    .sort((a, b) => a.rankOrder - b.rankOrder || a.title.localeCompare(b.title));
}

export function enrichmentFor(
  enrichments: QuestionEnrichmentResponse[],
  questionId: string
): QuestionEnrichmentResponse | null {
  return enrichments.find((e) => e.questionId === questionId) || null;
}

export function modelAnswerFor(
  answers: ModelAnswerResponse[],
  questionId: string
): ModelAnswerResponse | null {
  return answers.find((a) => a.questionId === questionId) || null;
}

export function progressSummary(rows: PracticeQuestionRow[]): PracticeProgressSummary {
  const total = rows.length;
  const answered = rows.filter(
    (r) => r.answerStatus === 'SUBMITTED' || r.answerStatus === 'EVALUATED'
  ).length;
  const scored = rows.filter((r) => r.latestScore != null);
  const averageScore =
    scored.length === 0
      ? null
      : scored.reduce((sum, r) => sum + (r.latestScore || 0), 0) / scored.length;
  const remaining = Math.max(0, total - answered);
  const percentComplete = total === 0 ? 0 : Math.round((answered / total) * 100);
  return { total, answered, remaining, averageScore, percentComplete };
}
