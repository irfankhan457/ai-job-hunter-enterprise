import { Component, OnInit, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { CreatePrepDialogComponent } from './create-prep-dialog.component';

/**
 * Route host for `/app/preparations/new` — opens create dialog, then navigates.
 */
@Component({
  selector: 'app-create-prep-page',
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
export class CreatePrepPage implements OnInit {
  private readonly dialog = inject(MatDialog);
  private readonly router = inject(Router);

  ngOnInit(): void {
    const ref = this.dialog.open(CreatePrepDialogComponent, {
      width: '520px',
      maxWidth: '95vw',
      disableClose: false,
      autoFocus: 'dialog',
    });
    ref.afterClosed().subscribe((created) => {
      if (created?.id) {
        this.router.navigate(['/app/preparations', created.id]);
      } else {
        this.router.navigate(['/app/preparations']);
      }
    });
  }
}
