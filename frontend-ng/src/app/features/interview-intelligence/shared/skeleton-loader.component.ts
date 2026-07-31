import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-ii-skeleton-loader',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="skeleton" role="status" aria-live="polite" aria-busy="true" [attr.aria-label]="label">
      @for (row of rows; track $index) {
        <div class="line" [style.width.%]="row"></div>
      }
      <span class="sr-only">{{ label }}</span>
    </div>
  `,
  styles: [
    `
      .skeleton {
        display: flex;
        flex-direction: column;
        gap: 0.75rem;
        padding: 0.5rem 0;
      }
      .line {
        height: 14px;
        border-radius: 6px;
        background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
        background-size: 200% 100%;
        animation: shimmer 1.2s ease-in-out infinite;
      }
      .sr-only {
        position: absolute;
        width: 1px;
        height: 1px;
        padding: 0;
        margin: -1px;
        overflow: hidden;
        clip: rect(0, 0, 0, 0);
        border: 0;
      }
      @keyframes shimmer {
        0% {
          background-position: 200% 0;
        }
        100% {
          background-position: -200% 0;
        }
      }
      @media (prefers-reduced-motion: reduce) {
        .line {
          animation: none;
        }
      }
    `,
  ],
})
export class SkeletonLoaderComponent {
  @Input() count = 4;
  @Input() label = 'Loading content';

  get rows(): number[] {
    const widths = [92, 78, 86, 64, 88, 72];
    return Array.from({ length: Math.max(1, this.count) }, (_, i) => widths[i % widths.length]);
  }
}
