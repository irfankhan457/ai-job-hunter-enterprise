import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { catchError, map, switchMap } from 'rxjs/operators';
import { ApiService } from '../../../core/api.service';
import {
  CreatePrepRequest,
  PrepWorkspaceResponse,
  PrepWorkspaceSummaryResponse,
  ProgressSummaryResponse,
  ReadinessStatusResponse,
  UpdatePrepMetadataRequest,
} from './models/interview-intelligence.models';
import { PrepListRow, summaryFallbackRow, toListRow } from './prep-metadata.util';

const BASE = '/api/v1/interview-intelligence';

@Injectable({ providedIn: 'root' })
export class InterviewPrepApiService {
  private readonly api = inject(ApiService);

  listPrep(page?: number, size?: number): Observable<PrepWorkspaceSummaryResponse[]> {
    const params: string[] = [];
    if (page != null) {
      params.push(`page=${page}`);
    }
    if (size != null) {
      params.push(`size=${size}`);
    }
    const qs = params.length ? `?${params.join('&')}` : '';
    return this.api.get<PrepWorkspaceSummaryResponse[]>(`${BASE}/prep${qs}`);
  }

  /**
   * List summaries then enrich with detail (job/company/profile labels).
   * Falls back to summary-only rows if a detail call fails.
   */
  listPrepRows(page = 0, size = 50): Observable<PrepListRow[]> {
    return this.listPrep(page, size).pipe(
      switchMap((summaries) => {
        if (!summaries?.length) {
          return of([] as PrepListRow[]);
        }
        return forkJoin(
          summaries.map((s) =>
            this.getPrep(s.id).pipe(
              map((detail) => toListRow(detail)),
              catchError(() => of(summaryFallbackRow(s)))
            )
          )
        );
      })
    );
  }

  createPrep(body: CreatePrepRequest): Observable<PrepWorkspaceResponse> {
    return this.api.post<PrepWorkspaceResponse>(`${BASE}/prep`, body);
  }

  getPrep(prepId: string): Observable<PrepWorkspaceResponse> {
    return this.api.get<PrepWorkspaceResponse>(`${BASE}/prep/${prepId}`);
  }

  updateMetadata(prepId: string, body: UpdatePrepMetadataRequest): Observable<PrepWorkspaceResponse> {
    return this.api.put<PrepWorkspaceResponse>(`${BASE}/prep/${prepId}/metadata`, body);
  }

  getProgress(prepId: string): Observable<ProgressSummaryResponse> {
    return this.api.get<ProgressSummaryResponse>(`${BASE}/prep/${prepId}/progress`);
  }

  getReadinessStatus(prepId: string): Observable<ReadinessStatusResponse> {
    return this.api.get<ReadinessStatusResponse>(`${BASE}/prep/${prepId}/readiness`);
  }

  /** Soft-delete (archive) prep workspace. */
  deletePrep(prepId: string): Observable<void> {
    return this.api.delete<void>(`${BASE}/prep/${prepId}`);
  }

  archivePrep(prepId: string): Observable<void> {
    return this.deletePrep(prepId);
  }
}
