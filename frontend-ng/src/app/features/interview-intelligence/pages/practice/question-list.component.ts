import { DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  Output,
  computed,
  signal,
} from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { AnswerStatus, PracticeQuestionRow } from '../../api/practice-workspace.util';

type SortKey = 'title' | 'category' | 'difficulty' | 'technology' | 'status' | 'rankOrder';

@Component({
  selector: 'app-question-list',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    DecimalPipe,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatListModule,
    MatButtonModule,
  ],
  template: `
    <div class="filters">
      <mat-form-field appearance="outline" class="search">
        <mat-label>Search</mat-label>
        <mat-icon matPrefix>search</mat-icon>
        <input matInput [formControl]="searchCtrl" placeholder="Question text…" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Category</mat-label>
        <mat-select [formControl]="categoryCtrl">
          <mat-option value="">All</mat-option>
          @for (c of categories(); track c) {
            <mat-option [value]="c">{{ c }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Difficulty</mat-label>
        <mat-select [formControl]="difficultyCtrl">
          <mat-option value="">All</mat-option>
          @for (d of difficulties(); track d) {
            <mat-option [value]="d">{{ d }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Technology</mat-label>
        <mat-select [formControl]="technologyCtrl">
          <mat-option value="">All</mat-option>
          @for (t of technologies(); track t) {
            <mat-option [value]="t">{{ t }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Sort</mat-label>
        <mat-select [formControl]="sortCtrl">
          <mat-option value="rankOrder">Rank</mat-option>
          <mat-option value="title">Title</mat-option>
          <mat-option value="category">Category</mat-option>
          <mat-option value="difficulty">Difficulty</mat-option>
          <mat-option value="technology">Technology</mat-option>
          <mat-option value="status">Status</mat-option>
        </mat-select>
      </mat-form-field>
      <button mat-stroked-button type="button" (click)="toggleDir()">
        <mat-icon>{{ sortDir() === 'asc' ? 'arrow_upward' : 'arrow_downward' }}</mat-icon>
      </button>
    </div>

    <mat-nav-list class="list">
      @for (q of filtered(); track q.id) {
        <a
          mat-list-item
          class="item"
          [class.active]="q.id === selectedId"
          href="#"
          role="button"
          [attr.aria-current]="q.id === selectedId ? 'true' : null"
          (click)="onSelect($event, q.id)"
          (keydown.enter)="onSelect($event, q.id)"
          (keydown.space)="onSelect($event, q.id)"
        >
          <div matListItemTitle class="title">{{ q.title }}</div>
          <div matListItemLine class="meta">
            <span>{{ q.category }}</span>
            <span>· {{ q.difficulty }}</span>
            <span>· {{ q.technology }}</span>
          </div>
          <div matListItemMeta class="badges">
            @if (q.enriched) {
              <span class="badge ai">AI</span>
            }
            <span class="badge" [class]="statusClass(q.answerStatus)">{{ statusLabel(q.answerStatus) }}</span>
            @if (q.latestScore !== null && q.latestScore !== undefined) {
              <span class="score">{{ q.latestScore | number: '1.0-0' }}</span>
            }
          </div>
        </a>
      } @empty {
        <div class="empty">No questions match your filters.</div>
      }
    </mat-nav-list>
  `,
  styles: [
    `
      .filters {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 0.35rem 0.5rem;
        padding: 0.25rem 0.25rem 0.5rem;
      }
      .search {
        grid-column: 1 / -1;
      }
      .list {
        max-height: calc(100vh - 280px);
        overflow: auto;
        padding-top: 0;
      }
      .item {
        border-radius: 8px;
        margin-bottom: 0.25rem;
        cursor: pointer;
      }
      .item.active {
        background: rgba(37, 99, 235, 0.1);
      }
      .title {
        font-weight: 600;
        white-space: normal;
        line-height: 1.3;
      }
      .meta {
        font-size: 0.75rem !important;
        color: #64748b !important;
      }
      .badges {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 0.2rem;
      }
      .badge {
        font-size: 0.65rem;
        font-weight: 700;
        padding: 0.1rem 0.4rem;
        border-radius: 999px;
        background: #e2e8f0;
        color: #334155;
      }
      .badge.ai {
        background: #dbeafe;
        color: #1d4ed8;
      }
      .badge.evaluated {
        background: #dcfce7;
        color: #166534;
      }
      .badge.submitted {
        background: #fef3c7;
        color: #92400e;
      }
      .badge.draft {
        background: #e0e7ff;
        color: #3730a3;
      }
      .score {
        font-size: 0.8rem;
        font-weight: 700;
        color: #0f172a;
      }
      .empty {
        padding: 1rem;
        color: #94a3b8;
        text-align: center;
      }
    `,
  ],
})
export class QuestionListComponent {
  private readonly rowsSignal = signal<PracticeQuestionRow[]>([]);
  private readonly selectedSignal = signal<string | null>(null);

  @Input() set rows(value: PracticeQuestionRow[]) {
    this.rowsSignal.set(value || []);
  }
  @Input() set selectedId(value: string | null) {
    this.selectedSignal.set(value);
  }
  get selectedId(): string | null {
    return this.selectedSignal();
  }

  @Output() readonly questionSelected = new EventEmitter<string>();

  readonly searchCtrl = new FormControl('', { nonNullable: true });
  readonly categoryCtrl = new FormControl('', { nonNullable: true });
  readonly difficultyCtrl = new FormControl('', { nonNullable: true });
  readonly technologyCtrl = new FormControl('', { nonNullable: true });
  readonly sortCtrl = new FormControl<SortKey>('rankOrder', { nonNullable: true });
  readonly sortDir = signal<'asc' | 'desc'>('asc');

  readonly search = signal('');
  readonly category = signal('');
  readonly difficulty = signal('');
  readonly technology = signal('');
  readonly sortKey = signal<SortKey>('rankOrder');

  constructor() {
    this.searchCtrl.valueChanges.subscribe((v) => this.search.set(v));
    this.categoryCtrl.valueChanges.subscribe((v) => this.category.set(v));
    this.difficultyCtrl.valueChanges.subscribe((v) => this.difficulty.set(v));
    this.technologyCtrl.valueChanges.subscribe((v) => this.technology.set(v));
    this.sortCtrl.valueChanges.subscribe((v) => this.sortKey.set(v));
  }

  readonly categories = computed(() =>
    unique(this.rowsSignal().map((r) => r.category).filter((c) => c && c !== '—'))
  );
  readonly difficulties = computed(() =>
    unique(this.rowsSignal().map((r) => r.difficulty).filter((d) => d && d !== '—'))
  );
  readonly technologies = computed(() =>
    unique(this.rowsSignal().map((r) => r.technology).filter((t) => t && t !== '—'))
  );

  readonly filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    let list = this.rowsSignal().slice();
    if (q) {
      list = list.filter(
        (r) =>
          r.title.toLowerCase().includes(q) ||
          r.body.toLowerCase().includes(q) ||
          r.technology.toLowerCase().includes(q)
      );
    }
    if (this.category()) {
      list = list.filter((r) => r.category === this.category());
    }
    if (this.difficulty()) {
      list = list.filter((r) => r.difficulty === this.difficulty());
    }
    if (this.technology()) {
      list = list.filter((r) => r.technology === this.technology());
    }
    const key = this.sortKey();
    const dir = this.sortDir() === 'asc' ? 1 : -1;
    list.sort((a, b) => compare(a, b, key) * dir);
    return list;
  });

  toggleDir(): void {
    this.sortDir.update((d) => (d === 'asc' ? 'desc' : 'asc'));
  }

  onSelect(event: Event, id: string): void {
    event.preventDefault();
    this.questionSelected.emit(id);
  }

  statusLabel(s: AnswerStatus): string {
    switch (s) {
      case 'EVALUATED':
        return 'Scored';
      case 'SUBMITTED':
        return 'Submitted';
      case 'DRAFT':
        return 'Draft';
      default:
        return 'Open';
    }
  }

  statusClass(s: AnswerStatus): string {
    return s.toLowerCase();
  }
}

function unique(values: string[]): string[] {
  return Array.from(new Set(values)).sort((a, b) => a.localeCompare(b));
}

function compare(a: PracticeQuestionRow, b: PracticeQuestionRow, key: SortKey): number {
  if (key === 'rankOrder') {
    return a.rankOrder - b.rankOrder;
  }
  if (key === 'status') {
    return a.answerStatus.localeCompare(b.answerStatus);
  }
  return String(a[key] ?? '').localeCompare(String(b[key] ?? ''));
}
