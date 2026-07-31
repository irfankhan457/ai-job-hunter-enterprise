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
import { MockDraftService } from '../../api/mock-draft.service';

const MAX = 8000;

@Component({
  selector: 'app-mock-answer-editor',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title>Your answer</mat-card-title>
        <mat-card-subtitle>
          {{ chars() }} / {{ max }} characters
          @if (savedAt()) {
            · Draft saved
          }
          @if (disabled) {
            · Read-only
          }
        </mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <mat-form-field appearance="outline" class="full">
          <mat-label>Answer</mat-label>
          <textarea
            matInput
            rows="10"
            [formControl]="control"
            [maxlength]="max"
            [readonly]="disabled"
            placeholder="Respond as you would in a live interview…"
          ></textarea>
        </mat-form-field>
        <div class="actions">
          <button
            mat-flat-button
            color="primary"
            type="button"
            (click)="submit()"
            [disabled]="disabled || control.invalid || submitting"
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
      }
    `,
  ],
})
export class MockAnswerEditorComponent implements OnChanges, OnDestroy {
  private readonly drafts = inject(MockDraftService);
  private sub?: Subscription;

  @Input({ required: true }) sessionId!: string;
  @Input({ required: true }) mockItemId!: string;
  @Input() initialText = '';
  @Input() disabled = false;
  @Input() submitting = false;
  @Output() readonly submitAnswer = new EventEmitter<string>();

  readonly max = MAX;
  readonly control = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.minLength(1), Validators.maxLength(MAX)],
  });
  readonly chars = signal(0);
  readonly savedAt = signal<string | null>(null);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['mockItemId'] || changes['sessionId'] || changes['initialText'] || changes['disabled']) {
      this.bind();
    }
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  private bind(): void {
    this.sub?.unsubscribe();
    const draft = this.drafts.load(this.sessionId, this.mockItemId);
    const text = draft?.text || this.initialText || '';
    this.control.setValue(text, { emitEvent: false });
    this.chars.set(text.length);
    this.savedAt.set(draft?.updatedAt || null);
    if (this.disabled) {
      this.control.disable({ emitEvent: false });
    } else {
      this.control.enable({ emitEvent: false });
      this.sub = this.control.valueChanges
        .pipe(debounceTime(400), distinctUntilChanged())
        .subscribe((v) => {
          this.chars.set(v.length);
          const d = this.drafts.save(this.sessionId, this.mockItemId, v);
          this.savedAt.set(d.updatedAt);
        });
    }
  }

  submit(): void {
    if (this.control.invalid || this.disabled) {
      this.control.markAsTouched();
      return;
    }
    this.submitAnswer.emit(this.control.getRawValue().trim());
  }

  markSubmitted(): void {
    this.drafts.clear(this.sessionId, this.mockItemId);
    this.savedAt.set(null);
  }
}
