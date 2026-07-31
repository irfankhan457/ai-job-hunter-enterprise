import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/api.service';
import {
  CatalogMetadataResponse,
  EnrichmentBatchResponse,
  EnrichQuestionsRequest,
  GenerateModelAnswersRequest,
  GeneratedQuestionSetResponse,
  GenerateQuestionsRequest,
  ModelAnswerBatchResponse,
  ModelAnswerResponse,
  PreviewQuestionsRequest,
  PreviewQuestionSetResponse,
  QuestionEnrichmentResponse,
  QuestionResponse,
} from './models/interview-intelligence.models';

const BASE = '/api/v1/interview-intelligence';

@Injectable({ providedIn: 'root' })
export class InterviewQuestionsApiService {
  private readonly api = inject(ApiService);

  generate(prepId: string, body?: GenerateQuestionsRequest): Observable<GeneratedQuestionSetResponse> {
    return this.api.post<GeneratedQuestionSetResponse>(`${BASE}/questions/generate/${prepId}`, body ?? {});
  }

  preview(body: PreviewQuestionsRequest): Observable<PreviewQuestionSetResponse> {
    return this.api.post<PreviewQuestionSetResponse>(`${BASE}/questions/preview`, body);
  }

  listByPrep(prepId: string): Observable<QuestionResponse[]> {
    return this.api.get<QuestionResponse[]>(`${BASE}/questions/prep/${prepId}`);
  }

  listCategories(): Observable<string[]> {
    return this.api.get<string[]>(`${BASE}/questions/categories`);
  }

  listTechnologies(): Observable<string[]> {
    return this.api.get<string[]>(`${BASE}/questions/technologies`);
  }

  listDifficulties(): Observable<string[]> {
    return this.api.get<string[]>(`${BASE}/questions/difficulties`);
  }

  catalogMetadata(): Observable<CatalogMetadataResponse> {
    return this.api.get<CatalogMetadataResponse>(`${BASE}/questions/catalog`);
  }

  enrich(prepId: string, body?: EnrichQuestionsRequest): Observable<EnrichmentBatchResponse> {
    return this.api.post<EnrichmentBatchResponse>(`${BASE}/questions/enrich/${prepId}`, body ?? {});
  }

  reEnrich(prepId: string, body?: EnrichQuestionsRequest): Observable<EnrichmentBatchResponse> {
    return this.api.post<EnrichmentBatchResponse>(`${BASE}/questions/re-enrich/${prepId}`, body ?? {});
  }

  listEnriched(prepId: string): Observable<QuestionEnrichmentResponse[]> {
    return this.api.get<QuestionEnrichmentResponse[]>(`${BASE}/questions/enriched/${prepId}`);
  }

  generateModelAnswers(
    prepId: string,
    body?: GenerateModelAnswersRequest
  ): Observable<ModelAnswerBatchResponse> {
    return this.api.post<ModelAnswerBatchResponse>(`${BASE}/model-answers/generate/${prepId}`, body ?? {});
  }

  regenerateModelAnswers(
    prepId: string,
    body?: GenerateModelAnswersRequest
  ): Observable<ModelAnswerBatchResponse> {
    return this.api.post<ModelAnswerBatchResponse>(
      `${BASE}/model-answers/regenerate/${prepId}`,
      body ?? {}
    );
  }

  generateModelAnswerForQuestion(
    prepId: string,
    questionId: string
  ): Observable<ModelAnswerResponse> {
    return this.api.post<ModelAnswerResponse>(
      `${BASE}/model-answers/generate/${prepId}/${questionId}`,
      {}
    );
  }

  listModelAnswers(prepId: string): Observable<ModelAnswerResponse[]> {
    return this.api.get<ModelAnswerResponse[]>(`${BASE}/model-answers/${prepId}`);
  }

  getModelAnswer(prepId: string, questionId: string): Observable<ModelAnswerResponse> {
    return this.api.get<ModelAnswerResponse>(`${BASE}/model-answers/${prepId}/${questionId}`);
  }
}
