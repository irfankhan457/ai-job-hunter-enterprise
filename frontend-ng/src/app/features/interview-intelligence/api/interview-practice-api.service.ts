import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ApiService } from '../../../core/api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import { InterviewQuestionsApiService } from './interview-questions-api.service';
import {
  ModelAnswerResponse,
  PracticeEvaluationResponse,
  PrepWorkspaceResponse,
  QuestionEnrichmentResponse,
  QuestionResponse,
  SubmitPracticeRequest,
} from './models/interview-intelligence.models';
import { PracticeDraftService } from './practice-draft.service';
import {
  PracticeProgressSummary,
  PracticeQuestionRow,
  buildQuestionRows,
  enrichmentFor,
  latestPracticeForQuestion,
  modelAnswerFor,
  progressSummary,
} from './practice-workspace.util';

const BASE = '/api/v1/interview-intelligence/practice';

export interface PracticeWorkspaceBundle {
  prep: PrepWorkspaceResponse;
  questions: QuestionResponse[];
  enrichments: QuestionEnrichmentResponse[];
  modelAnswers: ModelAnswerResponse[];
  practices: PracticeEvaluationResponse[];
  rows: PracticeQuestionRow[];
  progress: PracticeProgressSummary;
  techCatalog: string[];
}

export interface PracticeQuestionBundle {
  question: QuestionResponse;
  enrichment: QuestionEnrichmentResponse | null;
  modelAnswer: ModelAnswerResponse | null;
  latestPractice: PracticeEvaluationResponse | null;
  history: PracticeEvaluationResponse[];
}

@Injectable({ providedIn: 'root' })
export class InterviewPracticeApiService {
  private readonly api = inject(ApiService);
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly questionsApi = inject(InterviewQuestionsApiService);
  private readonly drafts = inject(PracticeDraftService);

  submit(
    prepId: string,
    questionId: string,
    body: SubmitPracticeRequest
  ): Observable<PracticeEvaluationResponse> {
    return this.api.post<PracticeEvaluationResponse>(`${BASE}/submit/${prepId}/${questionId}`, body);
  }

  evaluate(prepId: string, practiceId: string): Observable<PracticeEvaluationResponse> {
    return this.api.post<PracticeEvaluationResponse>(`${BASE}/evaluate/${prepId}/${practiceId}`, {});
  }

  reEvaluate(prepId: string, practiceId: string): Observable<PracticeEvaluationResponse> {
    return this.api.post<PracticeEvaluationResponse>(
      `${BASE}/re-evaluate/${prepId}/${practiceId}`,
      {}
    );
  }

  listByPrep(prepId: string): Observable<PracticeEvaluationResponse[]> {
    return this.api.get<PracticeEvaluationResponse[]>(`${BASE}/${prepId}`);
  }

  history(prepId: string, questionId: string): Observable<PracticeEvaluationResponse[]> {
    return this.api.get<PracticeEvaluationResponse[]>(`${BASE}/history/${prepId}/${questionId}`);
  }

  getAnswer(prepId: string, practiceId: string): Observable<PracticeEvaluationResponse> {
    return this.api.get<PracticeEvaluationResponse>(`${BASE}/answer/${prepId}/${practiceId}`);
  }

  /**
   * Loads questions + enrichments + model answers + practices for a prep workspace.
   */
  loadWorkspace(prepId: string): Observable<PracticeWorkspaceBundle> {
    return forkJoin({
      prep: this.prepApi.getPrep(prepId),
      questions: this.questionsApi.listByPrep(prepId).pipe(catchError(() => of([] as QuestionResponse[]))),
      enrichments: this.questionsApi
        .listEnriched(prepId)
        .pipe(catchError(() => of([] as QuestionEnrichmentResponse[]))),
      modelAnswers: this.questionsApi
        .listModelAnswers(prepId)
        .pipe(catchError(() => of([] as ModelAnswerResponse[]))),
      practices: this.listByPrep(prepId).pipe(catchError(() => of([] as PracticeEvaluationResponse[]))),
      techCatalog: this.questionsApi.listTechnologies().pipe(catchError(() => of([] as string[]))),
    }).pipe(
      map(({ prep, questions, enrichments, modelAnswers, practices, techCatalog }) => {
        const draftIds = new Set(
          questions.filter((q) => this.drafts.hasDraft(prepId, q.id)).map((q) => q.id)
        );
        const rows = buildQuestionRows(questions, enrichments, practices, draftIds, techCatalog);
        return {
          prep,
          questions,
          enrichments,
          modelAnswers,
          practices,
          rows,
          progress: progressSummary(rows),
          techCatalog,
        };
      })
    );
  }

  loadQuestionBundle(
    prepId: string,
    questionId: string,
    bundle?: PracticeWorkspaceBundle
  ): Observable<PracticeQuestionBundle> {
    if (bundle) {
      const question = bundle.questions.find((q) => q.id === questionId);
      if (!question) {
        return this.loadQuestionBundle(prepId, questionId);
      }
      return of({
        question,
        enrichment: enrichmentFor(bundle.enrichments, questionId),
        modelAnswer: modelAnswerFor(bundle.modelAnswers, questionId),
        latestPractice: latestPracticeForQuestion(bundle.practices, questionId),
        history: bundle.practices
          .filter((p) => p.questionId === questionId)
          .slice()
          .sort((a, b) =>
            (b.evaluatedAt || b.createdAt || '').localeCompare(a.evaluatedAt || a.createdAt || '')
          ),
      });
    }
    return forkJoin({
      questions: this.questionsApi.listByPrep(prepId),
      enrichments: this.questionsApi.listEnriched(prepId).pipe(catchError(() => of([]))),
      modelAnswers: this.questionsApi.listModelAnswers(prepId).pipe(catchError(() => of([]))),
      history: this.history(prepId, questionId).pipe(catchError(() => of([]))),
    }).pipe(
      map(({ questions, enrichments, modelAnswers, history }) => {
        const question = questions.find((q) => q.id === questionId);
        if (!question) {
          throw new Error('Question not found');
        }
        return {
          question,
          enrichment: enrichmentFor(enrichments, questionId),
          modelAnswer: modelAnswerFor(modelAnswers, questionId),
          latestPractice: latestPracticeForQuestion(history, questionId),
          history,
        };
      })
    );
  }
}
