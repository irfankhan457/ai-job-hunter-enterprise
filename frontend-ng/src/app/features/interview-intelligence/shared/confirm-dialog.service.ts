import { Injectable, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { Observable, map } from 'rxjs';
import { ConfirmDialogComponent, ConfirmDialogData } from './confirm-dialog.component';

@Injectable({ providedIn: 'root' })
export class ConfirmDialogService {
  private readonly dialog = inject(MatDialog);

  open(data: ConfirmDialogData): Observable<boolean> {
    const ref = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(
      ConfirmDialogComponent,
      {
        data,
        width: '420px',
        maxWidth: '95vw',
        autoFocus: 'dialog',
        restoreFocus: true,
        ariaLabelledBy: 'ii-confirm-title',
        ariaDescribedBy: 'ii-confirm-desc',
        role: 'alertdialog',
      }
    );
    return ref.afterClosed().pipe(map((result) => result === true));
  }
}
