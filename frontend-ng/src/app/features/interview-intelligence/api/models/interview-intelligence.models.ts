/**
 * Typed DTOs aligned with backend Interview Intelligence REST contracts
 * (see docs/openapi-interview-intelligence.yaml).
 */

export interface CompanyContextDto {
  name?: string | null;
  notes?: string | null;
}

export interface InterviewMetaDto {
  type?: string | null;
  scheduledAt?: string | null;
}

export interface CreatePrepRequest {
  profileId: string;
  jobId: string;
  applicationId?: string | null;
  companyContext?: CompanyContextDto | null;
  interviewMeta?: InterviewMetaDto | null;
}

export interface UpdatePrepMetadataRequest {
  companyContext?: CompanyContextDto | null;
  interviewMeta?: InterviewMetaDto | null;
}

export interface PrepWorkspaceResponse {
  id: string;
  profileId: string;
  jobId: string;
  applicationId?: string | null;
  status: string;
  aiStatus?: string | null;
  readinessScore?: number | null;
  readinessBreakdown?: Record<string, unknown> | null;
  companyContext?: CompanyContextDto | null;
  interviewMeta?: InterviewMetaDto | null;
  profileDisplayName?: string | null;
  jobTitle?: string | null;
  jobCompany?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface PrepWorkspaceSummaryResponse {
  id: string;
  profileId: string;
  jobId: string;
  applicationId?: string | null;
  status: string;
  aiStatus?: string | null;
  readinessScore?: number | null;
  updatedAt?: string | null;
}

export interface ProgressSummaryResponse {
  workspaceId: string;
  status: string;
  readinessScore?: number | null;
  questionCount?: number | null;
  preparedQuestionCount?: number | null;
  learningItemCount?: number | null;
  learningItemsDone?: number | null;
  mockSessionCount?: number | null;
  mocksCompleted?: number | null;
  updatedAt?: string | null;
}

export interface ReadinessStatusResponse {
  workspaceId: string;
  readinessScore?: number | null;
  readinessBreakdown?: Record<string, unknown> | null;
  status: string;
  aiStatus?: string | null;
}

export interface GenerateQuestionsRequest {
  maxQuestions?: number | null;
  seed?: number | null;
  categories?: string[] | null;
  difficulties?: string[] | null;
  technologies?: string[] | null;
  replaceExisting?: boolean | null;
}

export interface PreviewQuestionsRequest {
  profileId: string;
  jobId: string;
  maxQuestions?: number | null;
  seed?: number | null;
  categories?: string[] | null;
  difficulties?: string[] | null;
  technologies?: string[] | null;
}

export interface QuestionResponse {
  id: string;
  workspaceId: string;
  category?: string | null;
  difficulty?: string | null;
  body: string;
  tags?: string[] | null;
  source?: string | null;
  confidence?: string | null;
  rankOrder?: number | null;
  favorite?: boolean | null;
  prepared?: boolean | null;
  hidden?: boolean | null;
}

export interface GeneratedQuestionSetResponse {
  workspaceId: string;
  generatedCount: number;
  questions: QuestionResponse[];
}

export interface PreviewQuestionDto {
  catalogId?: string | null;
  category?: string | null;
  difficulty?: string | null;
  body: string;
  tags?: string[] | null;
  matchScore?: number | null;
  rankOrder?: number | null;
}

export interface PreviewQuestionSetResponse {
  profileId: string;
  jobId: string;
  count: number;
  questions: PreviewQuestionDto[];
}

export interface CatalogMetadataResponse {
  categories: string[];
  technologies: string[];
  difficulties: string[];
  experienceLevels?: string[] | null;
}

export interface EnrichQuestionsRequest {
  maxQuestions?: number | null;
  force?: boolean | null;
}

export interface QuestionEnrichmentResponse {
  id: string;
  questionId: string;
  workspaceId: string;
  originalBody?: string | null;
  improvedWording?: string | null;
  followUpQuestions?: string[] | null;
  interviewHints?: string[] | null;
  discussionTopics?: string[] | null;
  difficultyExplanation?: string | null;
  questionIntent?: string | null;
  confidence?: string | null;
  aiProvider?: string | null;
  promptName?: string | null;
  promptVersion?: string | null;
  auditId?: string | null;
  generatedAt?: string | null;
}

export interface EnrichmentBatchResponse {
  workspaceId: string;
  requested: number;
  enriched: number;
  failed: number;
  aiStatus?: string | null;
  enrichments: QuestionEnrichmentResponse[];
}

export interface GenerateModelAnswersRequest {
  maxQuestions?: number | null;
  force?: boolean | null;
}

export interface ModelAnswerResponse {
  id: string;
  questionId: string;
  workspaceId: string;
  questionBody?: string | null;
  body?: string | null;
  keyDiscussionPoints?: string[] | null;
  importantConcepts?: string[] | null;
  commonMistakes?: string[] | null;
  followUpTopics?: string[] | null;
  suggestedDurationSec?: number | null;
  confidence?: string | null;
  aiProvider?: string | null;
  promptName?: string | null;
  promptVersion?: string | null;
  auditId?: string | null;
  generatedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface ModelAnswerBatchResponse {
  workspaceId: string;
  requested: number;
  generated: number;
  failed: number;
  aiStatus?: string | null;
  answers: ModelAnswerResponse[];
}

export interface SubmitPracticeRequest {
  answerText: string;
  evaluate?: boolean | null;
}

export interface PracticeEvaluationResponse {
  id: string;
  questionId: string;
  workspaceId: string;
  authorUserId?: string | null;
  modelAnswerId?: string | null;
  questionBody?: string | null;
  answerText?: string | null;
  overallScore?: number | null;
  technicalAccuracy?: number | null;
  completeness?: number | null;
  communicationQuality?: number | null;
  evaluationSummary?: string | null;
  strengths?: string[] | null;
  weaknesses?: string[] | null;
  missingConcepts?: string[] | null;
  improvementSuggestions?: string[] | null;
  followUpPractice?: string[] | null;
  confidence?: string | null;
  aiProvider?: string | null;
  promptName?: string | null;
  promptVersion?: string | null;
  auditId?: string | null;
  evaluatedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface CreateMockSessionRequest {
  prepId: string;
  mode?: 'QUICK' | 'STANDARD' | 'DEEP' | string | null;
  questionCount?: number | null;
  technologies?: string[] | null;
  difficulties?: string[] | null;
  experienceLevel?: string | null;
  timeLimitSec?: number | null;
  seed?: number | null;
  enrichQuestions?: boolean | null;
}

export interface SubmitMockAnswerRequest {
  mockItemId: string;
  answerText: string;
  durationSec?: number | null;
}

export interface MockQuestionItemDto {
  id: string;
  questionId: string;
  ordinal: number;
  questionBody?: string | null;
  timeLimitSec?: number | null;
  answered?: boolean | null;
  score?: number | null;
}

export interface MockQuestionScoreDto {
  mockItemId: string;
  questionId: string;
  ordinal: number;
  category?: string | null;
  score?: number | null;
  questionSnapshot?: string | null;
}

export interface MockSessionSummaryDto {
  totalScore?: number | null;
  averageScore?: number | null;
  questionCount?: number | null;
  answeredCount?: number | null;
  completionPercent?: number | null;
  totalTimeSec?: number | null;
  strongestTopics?: string[] | null;
  weakestTopics?: string[] | null;
  interviewSummary?: string | null;
  perQuestionScores?: MockQuestionScoreDto[] | null;
}

export interface MockSessionResponse {
  id: string;
  prepId: string;
  ownerUserId?: string | null;
  mode?: string | null;
  status: string;
  overallScore?: number | null;
  currentOrdinal?: number | null;
  questionCount?: number | null;
  answeredCount?: number | null;
  completionPercent?: number | null;
  totalTimeSec?: number | null;
  timeLimitSec?: number | null;
  startedAt?: string | null;
  pausedAt?: string | null;
  completedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
  items?: MockQuestionItemDto[] | null;
  summary?: MockSessionSummaryDto | null;
}

export interface MockSessionSummaryResponse {
  sessionId: string;
  prepId: string;
  mode?: string | null;
  status: string;
  summary?: MockSessionSummaryDto | null;
  startedAt?: string | null;
  completedAt?: string | null;
}

export interface SkillGapDto {
  topic: string;
  severity?: string | null;
  frequency?: number | null;
  sources?: string[] | null;
  evidence?: string[] | null;
}

export interface SkillGapsResponse {
  /** Backend field name */
  prepId?: string | null;
  workspaceId?: string | null;
  gapCount: number;
  gaps: SkillGapDto[];
  analyzedAt?: string | null;
}

export interface LearningPlanItemDto {
  id: string;
  workspaceId?: string | null;
  topic: string;
  status: string;
  planVersion?: number | null;
  /** Backend: estMinutes */
  estMinutes?: number | null;
  estimatedMinutes?: number | null;
  priority?: number | null;
  recommendation?: string | null;
  rationale?: string | null;
  notes?: string | null;
  relatedQuestionIds?: string[] | null;
  completedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface LearningPlanResponse {
  prepId?: string | null;
  workspaceId?: string | null;
  planVersion: number;
  totalItems: number;
  doneItems?: number | null;
  estimatedTotalMinutes?: number | null;
  roadmapSummary?: string | null;
  items: LearningPlanItemDto[];
  generatedAt?: string | null;
}

export interface UpdateLearningItemRequest {
  status?: string | null;
}

export interface ReadinessScoreResponse {
  prepId?: string | null;
  workspaceId?: string | null;
  overallScore: number;
  formulaVersion?: string | null;
  breakdown?: Record<string, number | unknown> | null;
  explanation?: string | null;
  computedAt?: string | null;
  generatedAt?: string | null;
  snapshotId?: string | null;
}

export interface LearningProgressEventDto {
  id: string;
  eventType: string;
  learningItemId?: string | null;
  detail?: string | null;
  payload?: string | null;
  createdAt?: string | null;
}

export interface LearningProgressResponse {
  prepId?: string | null;
  workspaceId?: string | null;
  readinessScore?: number | null;
  questionCount?: number | null;
  preparedCount?: number | null;
  modelAnswerCount?: number | null;
  practiceCount?: number | null;
  mockCompletedCount?: number | null;
  learningItemCount?: number | null;
  learningDoneCount?: number | null;
  learningCompletionPct?: number | null;
  nextRecommendation?: string | null;
  lastPracticeAt?: string | null;
  recentEvents?: LearningProgressEventDto[] | null;
  /** Legacy/simple list shape */
  events?: LearningProgressEventDto[] | null;
}

export interface RecommendationHistoryResponse {
  prepId?: string | null;
  workspaceId?: string | null;
  recommendations?: LearningPlanItemDto[] | null;
  items?: LearningPlanItemDto[] | null;
}
