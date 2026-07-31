import { Component, OnInit, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { ActivatedRoute, Router } from '@angular/router';
import { CreateMockDialogComponent } from './create-mock-dialog.component';

@Component({
  selector: 'app-mock-create-page',
  standalone: true,
  template: `<p class="hint">Opening create dialog…</p>`,
  styles: [
    `
      .hint {
        color: #64748b;
        padding: 2rem;
        text-align: center;
      }
    `,
  ],
})
export class MockCreatePage implements OnInit {
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  ngOnInit(): void {
    const prepId = this.route.snapshot.queryParamMap.get('prepId') || undefined;
    const ref = this.dialog.open(CreateMockDialogComponent, {
      width: '520px',
      maxWidth: '95vw',
      data: { prepId },
      autoFocus: 'dialog',
    });
    ref.afterClosed().subscribe((session) => {
      if (session?.id) {
        this.router.navigate(['/app/mock/session', session.id]);
      } else {
        this.router.navigate(['/app/mock']);
      }
    });
  }
}
