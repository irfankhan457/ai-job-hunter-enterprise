import { Injectable, inject } from '@angular/core';
import { InterviewLearningApiService } from './interview-learning-api.service';
import { InterviewMockApiService } from './interview-mock-api.service';
import { InterviewPracticeApiService } from './interview-practice-api.service';
import { InterviewPrepApiService } from './interview-prep-api.service';
import { InterviewQuestionsApiService } from './interview-questions-api.service';

/**
 * Facade over Interview Intelligence REST domains.
 * Feature pages should prefer domain services or this facade — never raw HttpClient paths.
 */
@Injectable({ providedIn: 'root' })
export class InterviewIntelligenceApiService {
  readonly prep = inject(InterviewPrepApiService);
  readonly questions = inject(InterviewQuestionsApiService);
  readonly practice = inject(InterviewPracticeApiService);
  readonly mock = inject(InterviewMockApiService);
  readonly learning = inject(InterviewLearningApiService);
}
