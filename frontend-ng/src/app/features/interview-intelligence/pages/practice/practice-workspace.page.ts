import {
  Component,
  DestroyRef,
  HostListener,
  OnInit,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ToastService } from '../../../../core/toast.service';
import {
  InterviewPracticeApiService,
  PracticeWorkspaceBundle,
} from '../../api/interview-practice-api.service';
import {
  ModelAnswerResponse,
  PracticeEvaluationResponse,
  QuestionEnrichmentResponse,
  QuestionResponse,
} from '../../api/models/interview-intelligence.models';
import { PracticeDraftService } from '../../api/practice-draft.service';
import {
  PracticeProgressSummary,
  PracticeQuestionRow,
  buildQuestionRows,
  enrichmentFor,
  latestPracticeForQuestion,
  modelAnswerFor,
  progressSummary,
} from '../../api/practice-workspace.util';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';
import { CritiqueResultComponent } from './critique-result.component';
import { ModelAnswerPanelComponent } from './model-answer-panel.component';
import { PracticeEditorComponent } from './practice-editor.component';
import { PracticeProgressComponent } from './practice-progress.component';
import { QuestionDetailPanelComponent } from './question-detail-panel.component';
import { QuestionListComponent } from './question-list.component';

@Component({
  selector: 'app-practice-workspace-page',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
    PracticeProgressComponent,
    QuestionListComponent,
    QuestionDetailPanelComponent,
    ModelAnswerPanelComponent,
    PracticeEditorComponent,
    CritiqueResultComponent,
  ],
  template: `
    @if (loading()) {
      <app-ii-page-title title="Practice" subtitle="Loading workspace…" />
      <app-ii-skeleton-loader [count]="8" />
    } @else if (error()) {
      <app-ii-page-title title="Practice" />
      <app-ii-error-panel title="Unable to load practice workspace" [message]="error()!" (retry)="load()" />
      <div class="mt">
        <a mat-stroked-button routerLink="/app/practice">Back</a>
      </div>
    } @else {
      <app-ii-page-title
        [title]="'Practice · ' + prepLabel()"
        subtitle="Answer questions, review model answers, and inspect AI critique."
      >
        <a mat-stroked-button routerLink="/app/practice">
          <mat-icon>arrow_back</mat-icon>
          Workspaces
        </a>
      </app-ii-page-title>

      <app-practice-progress [summary]="progress()" />

      @if (!rows().length) {
        <app-ii-empty-state
          icon="quiz"
          title="No questions yet"
          message="Generate questions for this preparation before practicing."
        >
          <a mat-flat-button color="primary" [routerLink]="['/app/preparations', prepId]">
            Open preparation
          </a>
        </app-ii-empty-state>
      } @else {
        <div class="split" [class.stacked]="stacked()">
          <aside class="left" [style.flexBasis.px]="leftWidth()" [style.maxWidth.%]="stacked() ? 100 : 48">
            <app-question-list
              [rows]="rows()"
              [selectedId]="selectedQuestionId()"
              (questionSelected)="onSelectQuestion($event)"
            />
          </aside>

          @if (!stacked()) {
            <div
              class="resizer"
              role="separator"
              aria-orientation="vertical"
              aria-label="Resize panels"
              (mousedown)="startResize($event)"
            ></div>
          }

          <section class="right">
            @if (!selectedQuestionId()) {
              <app-ii-empty-state
                icon="touch_app"
                title="Select a question"
                message="Pick a question from the list to practice."
              />
            } @else {
              <mat-tab-group animationDuration="0ms" class="tabs">
                <mat-tab label="Question">
                  <div class="tab-body">
                    <app-question-detail-panel
                      [question]="selectedQuestion()"
                      [enrichment]="selectedEnrichment()"
                    />
                  </div>
                </mat-tab>
                <mat-tab label="Model answer">
                  <div class="tab-body">
                    <app-model-answer-panel [answer]="selectedModelAnswer()" />
                  </div>
                </mat-tab>
                <mat-tab label="Your answer">
                  <div class="tab-body">
                    <app-practice-editor
                      #editor
                      [prepId]="prepId"
                      [questionId]="selectedQuestionId()!"
                      [initialText]="editorInitialText()"
                      [submitting]="submitting()"
                      (submitAnswer)="submit($event)"
                      (draftChanged)="onDraftChanged()"
                    />
                  </div>
                </mat-tab>
                <mat-tab label="Critique">
                  <div class="tab-body">
                    <app-critique-result [critique]="selectedCritique()" />
                  </div>
                </mat-tab>
              </mat-tab-group>
            }
          </section>
        </div>
      }
    }
  `,
  styles: [
    `
      .mt {
        margin-top: 1rem;
      }
      .split {
        display: flex;
        align-items: stretch;
        gap: 0;
        min-height: 60vh;
        background: #fff;
        border: 1px solid #e2e8f0;
        border-radius: 12px;
        overflow: hidden;
      }
      .left {
        flex: 0 0 auto;
        min-width: 240px;
        max-width: 48%;
        border-right: 1px solid #e2e8f0;
        overflow: auto;
        padding: 0.5rem;
      }
      .resizer {
        width: 6px;
        cursor: col-resize;
        background: #f1f5f9;
        flex: 0 0 6px;
      }
      .resizer:hover {
        background: #cbd5e1;
      }
      .right {
        flex: 1 1 auto;
        min-width: 0;
        overflow: auto;
      }
      .tabs {
        min-height: 100%;
      }
      .tab-body {
        padding: 0.75rem 1rem 1.25rem;
      }
      .split.stacked {
        flex-direction: column;
      }
      .split.stacked .left {
        max-width: 100%;
        border-right: none;
        border-bottom: 1px solid #e2e8f0;
        max-height: 40vh;
      }
      @media (max-width: 900px) {
        .split {
          flex-direction: column;
        }
        .left {
          max-width: 100% !important;
          flex-basis: auto !important;
          border-right: none;
          border-bottom: 1px solid #e2e8f0;
          max-height: 40vh;
        }
        .resizer {
          display: none;
        }
      }
    `,
  ],
})
export class PracticeWorkspacePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly practiceApi = inject(InterviewPracticeApiService);
  private readonly drafts = inject(PracticeDraftService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly editor = viewChild<PracticeEditorComponent>('editor');

  prepId = '';
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly prepLabel = signal('Workspace');
  readonly rows = signal<PracticeQuestionRow[]>([]);
  readonly progress = signal<PracticeProgressSummary | null>(null);
  readonly selectedQuestionId = signal<string | null>(null);
  readonly selectedQuestion = signal<QuestionResponse | null>(null);
  readonly selectedEnrichment = signal<QuestionEnrichmentResponse | null>(null);
  readonly selectedModelAnswer = signal<ModelAnswerResponse | null>(null);
  readonly selectedCritique = signal<PracticeEvaluationResponse | null>(null);
  readonly editorInitialText = signal('');
  readonly submitting = signal(false);
  readonly leftWidth = signal(340);
  readonly stacked = signal(false);

  private bundle: PracticeWorkspaceBundle | null = null;
  private resizing = false;

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const prepId = params.get('prepId') || '';
      const questionId = params.get('questionId');
      if (!prepId) {
        this.error.set('Missing preparation id.');
        this.loading.set(false);
        return;
      }
      if (prepId !== this.prepId) {
        this.prepId = prepId;
        this.load(questionId);
      } else {
        this.applySelection(questionId);
      }
    });
    this.updateStacked();
  }

  @HostListener('window:resize')
  onWindowResize(): void {
    this.updateStacked();
  }

  @HostListener('window:mousemove', ['$event'])
  onMouseMove(event: MouseEvent): void {
    if (!this.resizing || this.stacked()) {
      return;
    }
    const next = Math.min(560, Math.max(240, event.clientX - 16));
    this.leftWidth.set(next);
  }

  @HostListener('window:mouseup')
  onMouseUp(): void {
    this.resizing = false;
  }

  startResize(event: MouseEvent): void {
    event.preventDefault();
    this.resizing = true;
  }

  private updateStacked(): void {
    this.stacked.set(typeof window !== 'undefined' && window.innerWidth <= 900);
  }

  load(preferredQuestionId?: string | null): void {
    this.loading.set(true);
    this.error.set(null);
    this.practiceApi.loadWorkspace(this.prepId).subscribe({
      next: (bundle) => {
        this.bundle = bundle;
        this.prepLabel.set(
          bundle.prep.jobTitle
            ? `${bundle.prep.jobTitle}${bundle.prep.jobCompany ? ' @ ' + bundle.prep.jobCompany : ''}`
            : 'Workspace'
        );
        this.rows.set(bundle.rows);
        this.progress.set(bundle.progress);
        this.loading.set(false);
        const pick =
          preferredQuestionId && bundle.rows.some((r) => r.id === preferredQuestionId)
            ? preferredQuestionId
            : bundle.rows[0]?.id || null;
        this.applySelection(pick, true);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || err?.message || 'Failed to load practice data.');
      },
    });
  }

  onSelectQuestion(questionId: string): void {
    this.router.navigate(['/app/practice', this.prepId, questionId]);
  }

  private applySelection(questionId: string | null | undefined, replaceUrl = false): void {
    if (!this.bundle) {
      return;
    }
    if (!questionId) {
      this.selectedQuestionId.set(null);
      this.selectedQuestion.set(null);
      this.selectedEnrichment.set(null);
      this.selectedModelAnswer.set(null);
      this.selectedCritique.set(null);
      return;
    }
    const q = this.bundle.questions.find((x) => x.id === questionId) || null;
    if (!q) {
      this.selectedQuestionId.set(null);
      return;
    }
    this.selectedQuestionId.set(questionId);
    this.selectedQuestion.set(q);
    this.selectedEnrichment.set(enrichmentFor(this.bundle.enrichments, questionId));
    this.selectedModelAnswer.set(modelAnswerFor(this.bundle.modelAnswers, questionId));
    const latest = latestPracticeForQuestion(this.bundle.practices, questionId);
    this.selectedCritique.set(latest);
    const draft = this.drafts.load(this.prepId, questionId);
    this.editorInitialText.set(draft?.text || latest?.answerText || '');

    if (replaceUrl && !this.route.snapshot.paramMap.get('questionId')) {
      this.router.navigate(['/app/practice', this.prepId, questionId], { replaceUrl: true });
    }
  }

  onDraftChanged(): void {
    this.refreshRowsFromBundle();
  }

  submit(text: string): void {
    const qid = this.selectedQuestionId();
    if (!qid || !this.bundle) {
      return;
    }
    this.submitting.set(true);
    this.practiceApi.submit(this.prepId, qid, { answerText: text, evaluate: true }).subscribe({
      next: (result) => {
        this.submitting.set(false);
        this.editor()?.markSubmitted();
        // refresh practices in bundle
        const others = this.bundle!.practices.filter((p) => p.id !== result.id);
        this.bundle = {
          ...this.bundle!,
          practices: [result, ...others],
        };
        this.refreshRowsFromBundle();
        this.selectedCritique.set(result);
        this.editorInitialText.set(result.answerText || text);
        this.toast.success(
          result.overallScore != null
            ? `Submitted — score ${Math.round(result.overallScore)}`
            : 'Answer submitted.'
        );
      },
      error: (err) => {
        this.submitting.set(false);
        this.toast.error(err?.error?.detail || 'Submit failed.');
      },
    });
  }

  private refreshRowsFromBundle(): void {
    if (!this.bundle) {
      return;
    }
    const draftIds = new Set(
      this.bundle.questions.filter((q) => this.drafts.hasDraft(this.prepId, q.id)).map((q) => q.id)
    );
    const rows = buildQuestionRows(
      this.bundle.questions,
      this.bundle.enrichments,
      this.bundle.practices,
      draftIds,
      this.bundle.techCatalog
    );
    this.rows.set(rows);
    this.progress.set(progressSummary(rows));
  }
}
