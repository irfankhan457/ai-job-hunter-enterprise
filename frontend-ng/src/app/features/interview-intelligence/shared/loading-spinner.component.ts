import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-ii-loading-spinner',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatProgressSpinnerModule],
  template: `
    <div class="wrap" role="status" [attr.aria-label]="label" aria-live="polite">
      <mat-spinner [diameter]="diameter" />
      @if (label) {
        <p class="label">{{ label }}</p>
      }
    </div>
  `,
  styles: [
    `
      .wrap {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 1rem;
        padding: 2rem 1rem;
        min-height: 8rem;
      }
      .label {
        margin: 0;
        color: var(--ii-muted, #64748b);
        font-size: 0.9rem;
      }
    `,
  ],
})
export class LoadingSpinnerComponent {
  @Input() diameter = 40;
  @Input() label = 'Loading…';
}
