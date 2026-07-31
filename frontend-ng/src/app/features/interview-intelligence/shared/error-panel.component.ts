import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-ii-error-panel',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatCardModule, MatButtonModule, MatIconModule],
  template: `
    <mat-card appearance="outlined" class="panel" role="alert" aria-live="assertive">
      <mat-card-content class="content">
        <mat-icon color="warn" aria-hidden="true">error_outline</mat-icon>
        <div class="text">
          <div class="title" id="ii-error-title">{{ title }}</div>
          @if (message) {
            <div class="message" id="ii-error-message">{{ message }}</div>
          }
        </div>
        @if (retryable) {
          <button
            mat-stroked-button
            color="primary"
            type="button"
            [attr.aria-describedby]="message ? 'ii-error-message' : 'ii-error-title'"
            (click)="retry.emit()"
          >
            Retry
          </button>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .panel {
        border-color: #fecaca;
        background: var(--ii-error-bg, #fef2f2);
      }
      .content {
        display: flex;
        align-items: flex-start;
        gap: 0.75rem;
        flex-wrap: wrap;
      }
      .text {
        flex: 1;
        min-width: 0;
      }
      .title {
        font-weight: 600;
        color: var(--ii-error-fg, #991b1b);
      }
      .message {
        margin-top: 0.25rem;
        color: #7f1d1d;
        font-size: 0.9rem;
        white-space: pre-wrap;
      }
    `,
  ],
})
export class ErrorPanelComponent {
  @Input() title = 'Something went wrong';
  @Input() message = '';
  @Input() retryable = true;
  @Output() readonly retry = new EventEmitter<void>();
}
