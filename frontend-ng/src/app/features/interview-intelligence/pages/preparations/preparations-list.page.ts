import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { ToastService } from '../../../../core/toast.service';
import { InterviewPrepApiService } from '../../api/interview-prep-api.service';
import { PrepListRow } from '../../api/prep-metadata.util';
import { ConfirmDialogService } from '../../shared/confirm-dialog.service';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ErrorPanelComponent } from '../../shared/error-panel.component';
import { PageTitleComponent } from '../../shared/page-title.component';
import { SkeletonLoaderComponent } from '../../shared/skeleton-loader.component';
import { CreatePrepDialogComponent } from './create-prep-dialog.component';

type SortKey = 'name' | 'company' | 'role' | 'status' | 'readiness' | 'lastUpdated';
type SortDir = 'asc' | 'desc';

@Component({
  selector: 'app-preparations-list-page',
  standalone: true,
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatDialogModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatSelectModule,
    MatTableModule,
    MatTooltipModule,
    PageTitleComponent,
    EmptyStateComponent,
    ErrorPanelComponent,
    SkeletonLoaderComponent,
  ],
  template: `
    <app-ii-page-title
      title="Preparations"
      subtitle="Interview prep workspaces for your profile and target roles."
    >
      <button mat-flat-button color="primary" type="button" (click)="openCreate()">
        <mat-icon>add</mat-icon>
        New preparation
      </button>
    </app-ii-page-title>

    <mat-card appearance="outlined" class="filters">
      <mat-card-content class="filters-row">
        <mat-form-field appearance="outline" class="search">
          <mat-label>Search</mat-label>
          <mat-icon matPrefix>search</mat-icon>
          <input matInput [formControl]="searchCtrl" placeholder="Name, company, role…" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Status</mat-label>
          <mat-select [formControl]="statusCtrl">
            <mat-option value="">All</mat-option>
            @for (s of statusOptions; track s) {
              <mat-option [value]="s">{{ s }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Sort by</mat-label>
          <mat-select [formControl]="sortCtrl">
            <mat-option value="lastUpdated">Last updated</mat-option>
            <mat-option value="name">Name</mat-option>
            <mat-option value="company">Company</mat-option>
            <mat-option value="role">Role</mat-option>
            <mat-option value="status">Status</mat-option>
            <mat-option value="readiness">Readiness</mat-option>
          </mat-select>
        </mat-form-field>
        <button mat-stroked-button type="button" (click)="toggleSortDir()" [matTooltip]="'Sort ' + sortDir()">
          <mat-icon>{{ sortDir() === 'asc' ? 'arrow_upward' : 'arrow_downward' }}</mat-icon>
          {{ sortDir() === 'asc' ? 'Asc' : 'Desc' }}
        </button>
      </mat-card-content>
    </mat-card>

    @if (loading()) {
      <mat-card appearance="outlined">
        <mat-card-content>
          <app-ii-skeleton-loader [count]="6" />
        </mat-card-content>
      </mat-card>
    } @else if (error()) {
      <app-ii-error-panel title="Could not load preparations" [message]="error()!" (retry)="load()" />
    } @else if (!rows().length) {
      <app-ii-empty-state
        icon="folder_special"
        title="No preparations yet"
        message="Create a preparation workspace for a profile and job to start interview prep."
      >
        <button mat-flat-button color="primary" type="button" (click)="openCreate()">
          Create preparation
        </button>
      </app-ii-empty-state>
    } @else if (!filtered().length) {
      <app-ii-empty-state
        icon="filter_alt_off"
        title="No matches"
        message="Try adjusting search or status filters."
      >
        <button mat-stroked-button type="button" (click)="clearFilters()">Clear filters</button>
      </app-ii-empty-state>
    } @else {
      <div class="table-wrap">
        <table mat-table [dataSource]="filtered()" class="mat-elevation-z0 table">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let row">
              <a class="link" [routerLink]="['/app/preparations', row.id]">{{ row.name }}</a>
            </td>
          </ng-container>
          <ng-container matColumnDef="company">
            <th mat-header-cell *matHeaderCellDef>Company</th>
            <td mat-cell *matCellDef="let row">{{ row.company }}</td>
          </ng-container>
          <ng-container matColumnDef="role">
            <th mat-header-cell *matHeaderCellDef>Role</th>
            <td mat-cell *matCellDef="let row">{{ row.role }}</td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let row">
              <span class="chip">{{ row.status }}</span>
            </td>
          </ng-container>
          <ng-container matColumnDef="readiness">
            <th mat-header-cell *matHeaderCellDef>Readiness</th>
            <td mat-cell *matCellDef="let row" class="readiness-cell">
              <div class="readiness-label">{{ row.readiness | number: '1.0-0' }}%</div>
              <mat-progress-bar mode="determinate" [value]="row.readiness" />
            </td>
          </ng-container>
          <ng-container matColumnDef="lastUpdated">
            <th mat-header-cell *matHeaderCellDef>Last updated</th>
            <td mat-cell *matCellDef="let row">
              {{ row.lastUpdated ? (row.lastUpdated | date: 'medium') : '—' }}
            </td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef></th>
            <td mat-cell *matCellDef="let row" class="actions">
              <a mat-icon-button [routerLink]="['/app/preparations', row.id]" matTooltip="Open">
                <mat-icon>open_in_new</mat-icon>
              </a>
              <button
                mat-icon-button
                type="button"
                color="warn"
                matTooltip="Archive"
                (click)="archive(row); $event.stopPropagation()"
              >
                <mat-icon>archive</mat-icon>
              </button>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr
            mat-row
            *matRowDef="let row; columns: displayedColumns"
            class="row"
            (click)="goDetail(row.id)"
          ></tr>
        </table>
      </div>

      <!-- Mobile cards -->
      <div class="cards">
        @for (row of filtered(); track row.id) {
          <mat-card appearance="outlined" class="card" (click)="goDetail(row.id)">
            <mat-card-header>
              <mat-card-title>{{ row.name }}</mat-card-title>
              <mat-card-subtitle>{{ row.company }} · {{ row.role }}</mat-card-subtitle>
            </mat-card-header>
            <mat-card-content>
              <div class="card-meta">
                <span class="chip">{{ row.status }}</span>
                <span>{{ row.readiness | number: '1.0-0' }}% ready</span>
              </div>
              <mat-progress-bar mode="determinate" [value]="row.readiness" />
              <p class="muted">
                Updated {{ row.lastUpdated ? (row.lastUpdated | date: 'mediumDate') : '—' }}
              </p>
            </mat-card-content>
            <mat-card-actions align="end">
              <button mat-button color="warn" type="button" (click)="archive(row); $event.stopPropagation()">
                Archive
              </button>
              <a mat-button color="primary" [routerLink]="['/app/preparations', row.id]" (click)="$event.stopPropagation()">
                Open
              </a>
            </mat-card-actions>
          </mat-card>
        }
      </div>
    }
  `,
  styles: [
    `
      .filters {
        margin-bottom: 1rem;
      }
      .filters-row {
        display: flex;
        flex-wrap: wrap;
        gap: 0.75rem;
        align-items: center;
      }
      .search {
        flex: 1 1 220px;
        min-width: 180px;
      }
      .table-wrap {
        overflow: auto;
        background: #fff;
        border: 1px solid #e2e8f0;
        border-radius: 12px;
      }
      .table {
        width: 100%;
      }
      .link {
        color: #1d4ed8;
        font-weight: 600;
        text-decoration: none;
      }
      .link:hover {
        text-decoration: underline;
      }
      .chip {
        display: inline-block;
        padding: 0.15rem 0.55rem;
        border-radius: 999px;
        background: #e0e7ff;
        color: #3730a3;
        font-size: 0.75rem;
        font-weight: 600;
      }
      .readiness-cell {
        min-width: 120px;
      }
      .readiness-label {
        font-size: 0.8rem;
        margin-bottom: 0.25rem;
        color: #475569;
      }
      .row {
        cursor: pointer;
      }
      .row:hover {
        background: #f8fafc;
      }
      .actions {
        white-space: nowrap;
      }
      .cards {
        display: none;
        flex-direction: column;
        gap: 0.75rem;
      }
      .card {
        cursor: pointer;
      }
      .card-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 0.5rem;
        font-size: 0.85rem;
        color: #475569;
      }
      .muted {
        color: #94a3b8;
        font-size: 0.85rem;
        margin: 0.5rem 0 0;
      }
      @media (max-width: 900px) {
        .table-wrap {
          display: none;
        }
        .cards {
          display: flex;
        }
      }
    `,
  ],
})
export class PreparationsListPage implements OnInit {
  private readonly prepApi = inject(InterviewPrepApiService);
  private readonly dialog = inject(MatDialog);
  private readonly confirm = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly displayedColumns = [
    'name',
    'company',
    'role',
    'status',
    'readiness',
    'lastUpdated',
    'actions',
  ];
  readonly statusOptions = ['DRAFT', 'GENERATING', 'READY', 'COMPLETED', 'ARCHIVED'];

  readonly searchCtrl = new FormControl('', { nonNullable: true });
  readonly statusCtrl = new FormControl('', { nonNullable: true });
  readonly sortCtrl = new FormControl<SortKey>('lastUpdated', { nonNullable: true });

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly rows = signal<PrepListRow[]>([]);
  readonly sortDir = signal<SortDir>('desc');
  readonly search = signal('');
  readonly statusFilter = signal('');
  readonly sortKey = signal<SortKey>('lastUpdated');

  readonly filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    const status = this.statusFilter();
    let list = this.rows().slice();
    if (q) {
      list = list.filter(
        (r) =>
          r.name.toLowerCase().includes(q) ||
          r.company.toLowerCase().includes(q) ||
          r.role.toLowerCase().includes(q) ||
          r.status.toLowerCase().includes(q)
      );
    }
    if (status) {
      list = list.filter((r) => r.status === status);
    }
    const key = this.sortKey();
    const dir = this.sortDir() === 'asc' ? 1 : -1;
    list.sort((a, b) => compareRows(a, b, key) * dir);
    return list;
  });

  constructor() {
    this.searchCtrl.valueChanges
      .pipe(debounceTime(200), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe((v) => this.search.set(v));
    this.statusCtrl.valueChanges.pipe(takeUntilDestroyed()).subscribe((v) => this.statusFilter.set(v));
    this.sortCtrl.valueChanges.pipe(takeUntilDestroyed()).subscribe((v) => this.sortKey.set(v));
  }

  ngOnInit(): void {
    this.load();
    this.route.queryParamMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      if (params.get('create') === '1') {
        this.openCreate();
      }
    });
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.prepApi.listPrepRows(0, 50).subscribe({
      next: (rows) => {
        this.rows.set(rows);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.detail || err?.message || 'Failed to load preparations.');
      },
    });
  }

  openCreate(): void {
    const ref = this.dialog.open(CreatePrepDialogComponent, {
      width: '520px',
      maxWidth: '95vw',
      autoFocus: 'dialog',
    });
    ref.afterClosed().subscribe((created) => {
      if (created) {
        this.load();
        this.router.navigate(['/app/preparations', created.id]);
      } else if (this.router.url.endsWith('/new')) {
        this.router.navigate(['/app/preparations']);
      }
    });
  }

  goDetail(id: string): void {
    this.router.navigate(['/app/preparations', id]);
  }

  toggleSortDir(): void {
    this.sortDir.update((d) => (d === 'asc' ? 'desc' : 'asc'));
  }

  clearFilters(): void {
    this.searchCtrl.setValue('');
    this.statusCtrl.setValue('');
  }

  archive(row: PrepListRow): void {
    this.confirm
      .open({
        title: 'Archive preparation?',
        message: `Archive “${row.name}”? This soft-deletes the workspace; you can still recover via backend tools if needed.`,
        confirmLabel: 'Archive',
        cancelLabel: 'Cancel',
        danger: true,
      })
      .subscribe((ok) => {
        if (!ok) {
          return;
        }
        this.prepApi.archivePrep(row.id).subscribe({
          next: () => {
            this.toast.success('Preparation archived.');
            this.load();
          },
          error: (err) => {
            this.toast.error(err?.error?.detail || 'Archive failed.');
          },
        });
      });
  }
}

function compareRows(a: PrepListRow, b: PrepListRow, key: SortKey): number {
  switch (key) {
    case 'readiness':
      return a.readiness - b.readiness;
    case 'lastUpdated': {
      const ta = a.lastUpdated ? new Date(a.lastUpdated).getTime() : 0;
      const tb = b.lastUpdated ? new Date(b.lastUpdated).getTime() : 0;
      return ta - tb;
    }
    default: {
      const sa = String(a[key] ?? '').toLowerCase();
      const sb = String(b[key] ?? '').toLowerCase();
      return sa.localeCompare(sb);
    }
  }
}
