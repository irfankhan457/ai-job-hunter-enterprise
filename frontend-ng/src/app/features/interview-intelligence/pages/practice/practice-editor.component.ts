import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
  inject,
  signal,
} from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Subscription, debounceTime, distinctUntilChanged } from 'rxjs';
import { PracticeDraftService } from '../../api/practice-draft.service';

const MAX_CHARS = 8000;

@Component({
  selector: 'app-practice-editor',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title>Your answer</mat-card-title>
        <mat-card-subtitle>
          {{ charCount() }} / {{ maxChars }} characters
          @if (draftSavedAt()) {
            · Draft saved
          }
        </mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <mat-form-field appearance="outline" class="full">
          <mat-label>Practice answer</mat-label>
          <textarea
            matInput
            rows="12"
            [formControl]="control"
            [maxlength]="maxChars"
            placeholder="Write your answer as you would in an interview…"
          ></textarea>
          @if (control.invalid && control.touched) {
            <mat-error>Answer is required (1–{{ maxChars }} characters)</mat-error>
          }
        </mat-form-field>
        <div class="actions">
          <button mat-stroked-button type="button" (click)="clearDraft()" [disabled]="submitting || !control.value">
            Clear draft
          </button>
          <button
            mat-flat-button
            color="primary"
            type="button"
            (click)="onSubmit()"
            [disabled]="control.invalid || submitting"
          >
            {{ submitting ? 'Submitting…' : 'Submit answer' }}
          </button>
        </div>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .full {
        width: 100%;
      }
      .actions {
        display: flex;
        justify-content: flex-end;
        gap: 0.5rem;
        flex-wrap: wrap;
      }
      textarea {
        font-family: inherit;
        line-height: 1.5;
      }
    `,
  ],
})
export class PracticeEditorComponent implements OnChanges, OnDestroy {
  private readonly drafts = inject(PracticeDraftService);
  private sub?: Subscription;

  @Input({ required: true }) prepId!: string;
  @Input({ required: true }) questionId!: string;
  @Input() initialText = '';
  @Input() submitting = false;
  @Output() readonly submitAnswer = new EventEmitter<string>();
  @Output() readonly draftChanged = new EventEmitter<string>();

  readonly maxChars = MAX_CHARS;
  readonly control = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(MAX_CHARS), Validators.minLength(1)],
  });
  readonly charCount = signal(0);
  readonly draftSavedAt = signal<string | null>(null);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['questionId'] || changes['prepId'] || changes['initialText']) {
      this.bindQuestion();
    }
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  private bindQuestion(): void {
    this.sub?.unsubscribe();
    const draft = this.drafts.load(this.prepId, this.questionId);
    const text = draft?.text || this.initialText || '';
    this.control.setValue(text, { emitEvent: false });
    this.charCount.set(text.length);
    this.draftSavedAt.set(draft?.updatedAt || null);

    this.sub = this.control.valueChanges
      .pipe(debounceTime(400), distinctUntilChanged())
      .subscribe((value) => {
        this.charCount.set(value.length);
        if (this.prepId && this.questionId) {
          const saved = this.drafts.save(this.prepId, this.questionId, value);
          this.draftSavedAt.set(saved.updatedAt);
          this.draftChanged.emit(value);
        }
      });
  }

  onSubmit(): void {
    if (this.control.invalid) {
      this.control.markAsTouched();
      return;
    }
    this.submitAnswer.emit(this.control.value.trim());
  }

  clearDraft(): void {
    this.control.setValue('');
    this.drafts.clear(this.prepId, this.questionId);
    this.draftSavedAt.set(null);
    this.draftChanged.emit('');
  }

  /** Called after successful submit to clear local draft. */
  markSubmitted(): void {
    this.drafts.clear(this.prepId, this.questionId);
    this.draftSavedAt.set(null);
  }
}
