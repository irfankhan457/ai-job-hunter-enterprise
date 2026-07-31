import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-ii-page-title',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <header class="header" role="banner">
      <div class="titles">
        <h1>{{ title }}</h1>
        @if (subtitle) {
          <p class="subtitle">{{ subtitle }}</p>
        }
      </div>
      <div class="actions" role="toolbar" [attr.aria-label]="title + ' actions'">
        <ng-content />
      </div>
    </header>
  `,
  styles: [
    `
      .header {
        display: flex;
        flex-wrap: wrap;
        align-items: flex-start;
        justify-content: space-between;
        gap: 1rem;
        margin-bottom: 1.25rem;
      }
      h1 {
        margin: 0;
        font-size: clamp(1.25rem, 2.5vw, 1.5rem);
        font-weight: 700;
        letter-spacing: -0.02em;
        color: var(--ii-text, #0f172a);
      }
      .subtitle {
        margin: 0.35rem 0 0;
        color: var(--ii-muted, #64748b);
        max-width: 42rem;
        line-height: 1.45;
      }
      .actions {
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        align-items: center;
      }
      @media (max-width: 600px) {
        .header {
          margin-bottom: 1rem;
        }
        .actions {
          width: 100%;
        }
      }
    `,
  ],
})
export class PageTitleComponent {
  @Input({ required: true }) title!: string;
  @Input() subtitle = '';
}
