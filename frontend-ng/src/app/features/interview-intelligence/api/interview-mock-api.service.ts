import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ApiService } from '../../../core/api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import {
  CreateMockSessionRequest,
  MockQuestionItemDto,
  MockSessionResponse,
  MockSessionSummaryResponse,
  SubmitMockAnswerRequest,
} from './models/interview-intelligence.models';
import {
  MockHistoryRow,
  PrepMockStats,
  buildPrepMockStats,
  toHistoryRows,
} from './mock-workspace.util';

const BASE = '/api/v1/interview-intelligence/mock';

export interface MockDashboardData {
  prepStats: PrepMockStats[];
  recentSessions: MockSessionResponse[];
  historyRows: MockHistoryRow[];
}

@Injectable({ providedIn: 'root' })
export class InterviewMockApiService {
  private readonly api = inject(ApiService);
  private readonly prepApi = inject(InterviewPrepApiService);

  createSession(body: CreateMockSessionRequest): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions`, body);
  }

  start(sessionId: string): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/start`, {});
  }

  nextQuestion(sessionId: string): Observable<MockQuestionItemDto> {
    return this.api.get<MockQuestionItemDto>(`${BASE}/sessions/${sessionId}/next`);
  }

  submitAnswer(sessionId: string, body: SubmitMockAnswerRequest): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/answers`, body);
  }

  pause(sessionId: string): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/pause`, {});
  }

  resume(sessionId: string): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/resume`, {});
  }

  complete(sessionId: string): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/complete`, {});
  }

  cancel(sessionId: string): Observable<MockSessionResponse> {
    return this.api.post<MockSessionResponse>(`${BASE}/sessions/${sessionId}/cancel`, {});
  }

  getSession(sessionId: string): Observable<MockSessionResponse> {
    return this.api.get<MockSessionResponse>(`${BASE}/sessions/${sessionId}`);
  }

  getSummary(sessionId: string): Observable<MockSessionSummaryResponse> {
    return this.api.get<MockSessionSummaryResponse>(`${BASE}/sessions/${sessionId}/summary`);
  }

  historyByPrep(prepId: string): Observable<MockSessionResponse[]> {
    return this.api.get<MockSessionResponse[]>(`${BASE}/history/prep/${prepId}`);
  }

  history(): Observable<MockSessionResponse[]> {
    return this.api.get<MockSessionResponse[]>(`${BASE}/history`);
  }

  /** Dashboard: prep workspaces + mock history aggregates. */
  loadDashboard(): Observable<MockDashboardData> {
    return forkJoin({
      preps: this.prepApi.listPrepRows(0, 50).pipe(catchError(() => of([]))),
      sessions: this.history().pipe(catchError(() => of([] as MockSessionResponse[]))),
    }).pipe(
      map(({ preps, sessions }) => {
        const active = preps.filter((p) => p.status !== 'ARCHIVED');
        const labels = new Map(active.map((p) => [p.id, p.name] as const));
        // also label unknown preps from sessions
        for (const s of sessions) {
          if (!labels.has(s.prepId)) {
            labels.set(s.prepId, `Prep ${s.prepId.slice(0, 8)}…`);
          }
        }
        return {
          prepStats: buildPrepMockStats(active, sessions),
          recentSessions: sessions.slice(0, 8),
          historyRows: toHistoryRows(sessions, labels),
        };
      })
    );
  }
}
