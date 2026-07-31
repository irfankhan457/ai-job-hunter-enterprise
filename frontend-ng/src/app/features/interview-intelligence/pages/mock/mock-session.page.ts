import {
  Component,
  DestroyRef,
  OnDestroy,
  OnInit,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ToastService } from '../../../../core/toast.service';
import { InterviewMockApiService } from '../../api/interview-mock-api.service';
import { MockDraftService } from '../../api/mock-draft.service';
import {
  MockQuestionItemDto,
  MockSessionResponse,
  MockSessionSummaryDto,
} from '../../api/models/interview-intelligence.models';
import { ConfirmDialogService } from '../../shared/confirm-dialog.service';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';
import { CreateMockDialogComponent } from './create-mock-dialog.component';
import { MatDialog } from '@angular/material/dialog';
import { MockAnswerEditorComponent } from './mock-answer-editor.component';
import { MockLiveProgressComponent } from './mock-live-progress.component';
import { MockSummaryComponent } from './mock-summary.component';

@Component({
  selector: 'app-mock-session-page',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
    MockLiveProgressComponent,
    MockAnswerEditorComponent,
    MockSummaryComponent,
  ],
  template: `
    @if (loading()) {
      <app-ii-page-title title="Mock session" subtitle="Loading…" />
      <app-ii-skeleton-loader [count]="6" />
    } @else if (error()) {
      <app-ii-page-title title="Mock session" />
      <app-ii-error-panel title="Unable to load session" [message]="error()!" (retry)="load()" />
      <div class="mt"><a mat-stroked-button routerLink="/app/mock">Dashboard</a></div>
    } @else if (isTerminal()) {
      <app-ii-page-title [title]="'Mock · ' + (session()?.mode || '')" [subtitle]="session()?.status || ''">
        <a mat-stroked-button routerLink="/app/mock">Dashboard</a>
      </app-ii-page-title>
      <app-mock-summary
        [session]="session()"
        [summary]="summary()"
        (restart)="restart()"
      />
    } @else {
      <app-ii-page-title
        [title]="'Mock · ' + (session()?.mode || 'Session')"
        [subtitle]="session()?.status || ''"
      >
        <a mat-stroked-button routerLink="/app/mock">Exit</a>
        @if (session()?.status === 'IN_PROGRESS') {
          <button mat-stroked-button type="button" (click)="pause()">
            <mat-icon>pause</mat-icon>
            Pause
          </button>
        }
        @if (session()?.status === 'PAUSED' || session()?.status === 'READY') {
          <button mat-flat-button color="primary" type="button" (click)="resumeOrStart()">
            <mat-icon>play_arrow</mat-icon>
            {{ session()?.status === 'READY' ? 'Start' : 'Resume' }}
          </button>
        }
        <button mat-stroked-button color="warn" type="button" (click)="confirmComplete()">
          Complete
        </button>
      </app-ii-page-title>

      <app-mock-live-progress
        [answered]="session()?.answeredCount || 0"
        [total]="session()?.questionCount || items().length"
        [avgScore]="avgScore()"
        [elapsedSec]="elapsedSec()"
        [countdownSec]="countdownSec()"
        [percent]="percent()"
      />

      @if (!currentItem()) {
        <app-ii-empty-state
          icon="quiz"
          title="No current question"
          message="Start the session or advance to the next unanswered question."
        >
          <button mat-flat-button color="primary" type="button" (click)="resumeOrStart()">
            Start / next
          </button>
        </app-ii-empty-state>
      } @else {
        <div class="layout">
          <mat-card appearance="outlined" class="question">
            <mat-card-header>
              <mat-card-title>
                Question {{ currentItem()!.ordinal + 1 }}
                / {{ session()?.questionCount || items().length }}
              </mat-card-title>
              <mat-card-subtitle>
                Remaining unanswered: {{ remaining() }}
                @if (currentItem()!.answered) {
                  · Answered
                  @if (currentItem()!.score !== null && currentItem()!.score !== undefined) {
                    · Score {{ currentItem()!.score }}
                  }
                }
              </mat-card-subtitle>
            </mat-card-header>
            <mat-card-content>
              <p class="body">{{ currentItem()!.questionBody }}</p>
              <div class="nav">
                <button
                  mat-stroked-button
                  type="button"
                  (click)="previous()"
                  [disabled]="!canPrevious()"
                >
                  <mat-icon>chevron_left</mat-icon>
                  Previous
                </button>
                <button mat-stroked-button type="button" (click)="next()" [disabled]="busy()">
                  Next
                  <mat-icon iconPositionEnd>chevron_right</mat-icon>
                </button>
              </div>
            </mat-card-content>
          </mat-card>

          <app-mock-answer-editor
            #editor
            [sessionId]="sessionId"
            [mockItemId]="currentItem()!.id"
            [initialText]="''"
            [disabled]="!!currentItem()!.answered || session()?.status === 'PAUSED' || busy()"
            [submitting]="submitting()"
            (submitAnswer)="submit($event)"
          />
        </div>
      }
    }
  `,
  styles: [
    `
      .mt {
        margin-top: 1rem;
      }
      .layout {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 1rem;
      }
      .body {
        white-space: pre-wrap;
        line-height: 1.55;
        font-size: 1.05rem;
        color: #0f172a;
      }
      .nav {
        display: flex;
        justify-content: space-between;
        gap: 0.5rem;
        margin-top: 1rem;
      }
      @media (max-width: 900px) {
        .layout {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class MockSessionPage implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly mockApi = inject(InterviewMockApiService);
  private readonly drafts = inject(MockDraftService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmDialogService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly editor = viewChild<MockAnswerEditorComponent>('editor');

  sessionId = '';
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly session = signal<MockSessionResponse | null>(null);
  readonly summary = signal<MockSessionSummaryDto | null>(null);
  readonly items = signal<MockQuestionItemDto[]>([]);
  readonly currentIndex = signal(0);
  readonly submitting = signal(false);
  readonly busy = signal(false);
  readonly elapsedSec = signal(0);
  readonly countdownSec = signal(0);

  private elapsedTimer: ReturnType<typeof setInterval> | null = null;
  private countdownTimer: ReturnType<typeof setInterval> | null = null;
  private questionStartedAt = Date.now();

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      this.sessionId = params.get('sessionId') || '';
      if (!this.sessionId) {
        this.error.set('Missing session id.');
        this.loading.set(false);
        return;
      }
      this.load();
    });
  }

  ngOnDestroy(): void {
    this.clearTimers();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.mockApi.getSession(this.sessionId).subscribe({
      next: (s) => {
        this.applySession(s);
        this.loading.set(false);
        if (this.isTerminal()) {
          this.loadSummary();
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || 'Session not found.');
      },
    });
  }

  private applySession(s: MockSessionResponse): void {
    this.session.set(s);
    const items = (s.items || []).slice().sort((a, b) => a.ordinal - b.ordinal);
    this.items.set(items);
    this.summary.set(s.summary || null);

    // Focus current unanswered or currentOrdinal
    let idx = items.findIndex((i) => !i.answered);
    if (idx < 0 && typeof s.currentOrdinal === 'number') {
      idx = items.findIndex((i) => i.ordinal === s.currentOrdinal);
    }
    if (idx < 0) {
      idx = Math.max(0, items.length - 1);
    }
    this.currentIndex.set(idx);
    this.resetQuestionTimer();
    this.syncElapsedTimer();
  }

  currentItem(): MockQuestionItemDto | null {
    return this.items()[this.currentIndex()] || null;
  }

  isTerminal(): boolean {
    const st = this.session()?.status;
    return st === 'COMPLETED' || st === 'CANCELLED' || st === 'EXPIRED';
  }

  remaining(): number {
    return this.items().filter((i) => !i.answered).length;
  }

  percent(): number {
    const total = this.session()?.questionCount || this.items().length || 1;
    const answered = this.session()?.answeredCount || 0;
    return Math.min(100, Math.round((answered / total) * 100));
  }

  avgScore(): number | null {
    const scores = this.items()
      .map((i) => i.score)
      .filter((n): n is number => typeof n === 'number');
    if (!scores.length) {
      return this.session()?.overallScore ?? null;
    }
    return scores.reduce((a, b) => a + b, 0) / scores.length;
  }

  canPrevious(): boolean {
    const idx = this.currentIndex();
    for (let i = idx - 1; i >= 0; i--) {
      if (this.items()[i]?.answered) {
        return true;
      }
    }
    return false;
  }

  previous(): void {
    const idx = this.currentIndex();
    for (let i = idx - 1; i >= 0; i--) {
      if (this.items()[i]?.answered) {
        this.currentIndex.set(i);
        this.resetQuestionTimer();
        return;
      }
    }
  }

  next(): void {
    const items = this.items();
    const idx = this.currentIndex();
    // Prefer next unanswered after current
    for (let i = idx + 1; i < items.length; i++) {
      if (!items[i].answered) {
        this.currentIndex.set(i);
        this.resetQuestionTimer();
        return;
      }
    }
    // Or first unanswered
    const firstOpen = items.findIndex((i) => !i.answered);
    if (firstOpen >= 0) {
      this.currentIndex.set(firstOpen);
      this.resetQuestionTimer();
      return;
    }
    // Or move forward among answered
    if (idx < items.length - 1) {
      this.currentIndex.set(idx + 1);
      this.resetQuestionTimer();
    } else {
      this.toast.info('All questions answered. Complete the session when ready.');
    }
  }

  resumeOrStart(): void {
    const st = this.session()?.status;
    this.busy.set(true);
    const op =
      st === 'READY' || st === 'CREATED'
        ? this.mockApi.start(this.sessionId)
        : this.mockApi.resume(this.sessionId);
    op.subscribe({
      next: (s) => {
        this.busy.set(false);
        this.applySession(s);
        this.toast.success(st === 'READY' || st === 'CREATED' ? 'Session started.' : 'Session resumed.');
      },
      error: (err) => {
        this.busy.set(false);
        this.toast.error(err?.error?.detail || 'Could not start/resume.');
      },
    });
  }

  pause(): void {
    this.busy.set(true);
    this.mockApi.pause(this.sessionId).subscribe({
      next: (s) => {
        this.busy.set(false);
        this.applySession(s);
        this.toast.info('Session paused.');
      },
      error: (err) => {
        this.busy.set(false);
        this.toast.error(err?.error?.detail || 'Pause failed.');
      },
    });
  }

  submit(text: string): void {
    const item = this.currentItem();
    if (!item || item.answered) {
      return;
    }
    const durationSec = Math.max(1, Math.round((Date.now() - this.questionStartedAt) / 1000));
    this.submitting.set(true);
    this.mockApi
      .submitAnswer(this.sessionId, {
        mockItemId: item.id,
        answerText: text,
        durationSec,
      })
      .subscribe({
        next: (s) => {
          this.submitting.set(false);
          this.editor()?.markSubmitted();
          this.drafts.clear(this.sessionId, item.id);
          this.applySession(s);
          this.toast.success(
            item.score != null || s.items?.find((i) => i.id === item.id)?.score != null
              ? 'Answer submitted and evaluated.'
              : 'Answer submitted.'
          );
          // Auto-advance to next unanswered
          const open = (s.items || []).findIndex((i) => !i.answered);
          if (open >= 0) {
            this.currentIndex.set(open);
            this.resetQuestionTimer();
          } else if (s.status === 'COMPLETED') {
            this.loadSummary();
          }
        },
        error: (err) => {
          this.submitting.set(false);
          this.toast.error(err?.error?.detail || 'Submit failed.');
        },
      });
  }

  confirmComplete(): void {
    this.confirm
      .open({
        title: 'Complete mock session?',
        message: 'This finalizes scoring and builds the summary. You can still review history afterward.',
        confirmLabel: 'Complete',
        danger: false,
      })
      .subscribe((ok) => {
        if (!ok) {
          return;
        }
        this.busy.set(true);
        this.mockApi.complete(this.sessionId).subscribe({
          next: (s) => {
            this.busy.set(false);
            this.applySession(s);
            this.loadSummary();
            this.toast.success('Session completed.');
          },
          error: (err) => {
            this.busy.set(false);
            this.toast.error(err?.error?.detail || 'Complete failed.');
          },
        });
      });
  }

  private loadSummary(): void {
    this.mockApi.getSummary(this.sessionId).subscribe({
      next: (res) => {
        this.summary.set(res.summary || this.session()?.summary || null);
      },
      error: () => {
        this.summary.set(this.session()?.summary || null);
      },
    });
  }

  restart(): void {
    const prepId = this.session()?.prepId;
    const ref = this.dialog.open(CreateMockDialogComponent, {
      width: '520px',
      maxWidth: '95vw',
      data: prepId ? { prepId } : null,
    });
    ref.afterClosed().subscribe((created) => {
      if (created?.id) {
        this.router.navigate(['/app/mock/session', created.id]);
      }
    });
  }

  private resetQuestionTimer(): void {
    this.clearCountdown();
    this.questionStartedAt = Date.now();
    const item = this.currentItem();
    const limit =
      item?.timeLimitSec ||
      this.session()?.timeLimitSec ||
      120;
    this.countdownSec.set(limit);
    if (this.session()?.status !== 'IN_PROGRESS' || item?.answered) {
      return;
    }
    this.countdownTimer = setInterval(() => {
      this.countdownSec.update((v) => {
        if (v <= 1) {
          this.clearCountdown();
          this.toast.info('Time is up for this question — submit when ready.');
          return 0;
        }
        return v - 1;
      });
    }, 1000);
  }

  private syncElapsedTimer(): void {
    this.clearElapsed();
    const started = this.session()?.startedAt;
    if (!started) {
      this.elapsedSec.set(this.session()?.totalTimeSec || 0);
      return;
    }
    const tick = () => {
      if (this.session()?.status === 'PAUSED') {
        this.elapsedSec.set(this.session()?.totalTimeSec || 0);
        return;
      }
      const base = new Date(started).getTime();
      const now = Date.now();
      this.elapsedSec.set(Math.max(0, Math.floor((now - base) / 1000)));
    };
    tick();
    if (this.session()?.status === 'IN_PROGRESS') {
      this.elapsedTimer = setInterval(tick, 1000);
    }
  }

  private clearTimers(): void {
    this.clearElapsed();
    this.clearCountdown();
  }

  private clearElapsed(): void {
    if (this.elapsedTimer) {
      clearInterval(this.elapsedTimer);
      this.elapsedTimer = null;
    }
  }

  private clearCountdown(): void {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
      this.countdownTimer = null;
    }
  }
}
