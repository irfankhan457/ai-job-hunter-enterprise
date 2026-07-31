import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-ii-empty-state',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIconModule, MatButtonModule],
  template: `
    <div class="empty" role="status" [attr.aria-label]="title">
      <mat-icon class="icon" aria-hidden="true">{{ icon }}</mat-icon>
      <h2 class="title">{{ title }}</h2>
      @if (message) {
        <p class="message">{{ message }}</p>
      }
      <div class="actions">
        <ng-content />
      </div>
    </div>
  `,
  styles: [
    `
      .empty {
        display: flex;
        flex-direction: column;
        align-items: center;
        text-align: center;
        padding: 2.5rem 1.25rem;
        border: 1px dashed var(--ii-border, #cbd5e1);
        border-radius: var(--ii-radius, 12px);
        background: var(--ii-surface, #fff);
      }
      .icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        color: var(--ii-muted-2, #94a3b8);
        margin-bottom: 0.75rem;
      }
      .title {
        margin: 0;
        font-size: 1.15rem;
        font-weight: 600;
        color: var(--ii-text, #0f172a);
      }
      .message {
        margin: 0.5rem 0 0;
        max-width: 28rem;
        color: var(--ii-muted, #64748b);
        line-height: 1.5;
      }
      .actions {
        margin-top: 1.25rem;
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        justify-content: center;
      }
      @media (max-width: 600px) {
        .empty {
          padding: 1.75rem 1rem;
        }
      }
    `,
  ],
})
export class EmptyStateComponent {
  @Input() title = 'Nothing here yet';
  @Input() message = '';
  @Input() icon = 'inbox';
}
