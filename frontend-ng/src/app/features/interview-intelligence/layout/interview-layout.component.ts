import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenav, MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Title } from '@angular/platform-browser';
import {
  ActivatedRoute,
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';
import { Subscription } from 'rxjs';
import { filter, map, startWith } from 'rxjs/operators';
import { BreadcrumbService, type MatBreadcrumbItem } from '../shared/breadcrumb.service';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  exact?: boolean;
}

@Component({
  selector: 'app-interview-layout',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
  ],
  template: `
    <a class="ii-skip-link" href="#ii-main-content" (click)="focusMain($event)">Skip to content</a>

    <mat-sidenav-container class="layout">
      <mat-sidenav
        #drawer
        [mode]="isHandset() ? 'over' : 'side'"
        [opened]="!isHandset() || sidenavOpen()"
        (closedStart)="sidenavOpen.set(false)"
        class="side"
        [attr.aria-label]="'Interview Intelligence navigation'"
      >
        <div class="side-brand">
          <mat-icon aria-hidden="true">school</mat-icon>
          <div>
            <div class="eyebrow">Interview Intelligence</div>
            <div class="side-title">Preparation suite</div>
          </div>
        </div>
        <mat-nav-list role="navigation" aria-label="Feature sections">
          @for (item of nav; track item.path) {
            <a
              mat-list-item
              [routerLink]="item.path"
              routerLinkActive="active"
              [routerLinkActiveOptions]="{ exact: item.exact === true }"
              [attr.aria-current]="isActive(item) ? 'page' : null"
              (click)="onNavClick()"
            >
              <mat-icon matListItemIcon aria-hidden="true">{{ item.icon }}</mat-icon>
              <span matListItemTitle>{{ item.label }}</span>
            </a>
          }
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content class="main">
        <mat-toolbar class="toolbar" color="primary" role="banner">
          @if (isHandset()) {
            <button
              mat-icon-button
              type="button"
              aria-label="Open navigation menu"
              [attr.aria-expanded]="sidenavOpen()"
              (click)="sidenavOpen.set(true)"
            >
              <mat-icon aria-hidden="true">menu</mat-icon>
            </button>
          }
          <span class="toolbar-title">Interview Intelligence</span>
          <span class="spacer"></span>
          <a mat-button routerLink="/app" aria-label="Return to application home">
            <mat-icon aria-hidden="true">home</mat-icon>
            <span class="hide-sm">App home</span>
          </a>
        </mat-toolbar>

        <nav class="breadcrumb" aria-label="Breadcrumb">
          <ol class="crumb-list">
            <li>
              <a routerLink="/app">App</a>
            </li>
            @for (crumb of breadcrumbs(); track trackCrumb($index, crumb); let last = $last) {
              <li>
                <mat-icon class="sep" aria-hidden="true">chevron_right</mat-icon>
                @if (!last && crumb.path) {
                  <a [routerLink]="crumb.path">{{ crumb.label }}</a>
                } @else {
                  <span aria-current="page">{{ crumb.label }}</span>
                }
              </li>
            }
          </ol>
        </nav>

        <div
          #mainContent
          id="ii-main-content"
          class="content ii-main-focus ii-page"
          tabindex="-1"
          role="main"
          [attr.aria-label]="pageTitle()"
        >
          <router-outlet />
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [
    `
      .layout {
        min-height: 100vh;
        background: var(--ii-bg, #f8fafc);
      }
      .side {
        width: 260px;
        border-right: 1px solid var(--ii-border, #e2e8f0);
        background: var(--ii-surface, #fff);
      }
      .side-brand {
        display: flex;
        gap: 0.75rem;
        align-items: center;
        padding: 1.25rem 1rem 0.75rem;
      }
      .side-brand mat-icon {
        color: var(--ii-primary, #2563eb);
      }
      .eyebrow {
        font-size: 0.7rem;
        letter-spacing: 0.08em;
        text-transform: uppercase;
        color: var(--ii-muted, #64748b);
      }
      .side-title {
        font-weight: 700;
        color: var(--ii-text, #0f172a);
      }
      a.active {
        background: rgba(37, 99, 235, 0.12) !important;
        color: var(--ii-primary-strong, #1d4ed8) !important;
        border-radius: 0.5rem;
      }
      .main {
        display: flex;
        flex-direction: column;
        min-height: 100vh;
      }
      .toolbar {
        position: sticky;
        top: 0;
        z-index: 2;
      }
      .toolbar-title {
        font-weight: 600;
        margin-left: 0.25rem;
      }
      .spacer {
        flex: 1;
      }
      .breadcrumb {
        padding: 0.75rem 1.25rem 0;
        font-size: 0.85rem;
        color: var(--ii-muted, #64748b);
      }
      .crumb-list {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        gap: 0.15rem;
        list-style: none;
        margin: 0;
        padding: 0;
      }
      .crumb-list li {
        display: inline-flex;
        align-items: center;
      }
      .breadcrumb a {
        color: var(--ii-primary, #2563eb);
        text-decoration: none;
      }
      .breadcrumb a:hover {
        text-decoration: underline;
      }
      .sep {
        font-size: 16px;
        width: 16px;
        height: 16px;
        color: var(--ii-muted-2, #94a3b8);
      }
      .content {
        padding: 1rem 1.25rem 2rem;
        flex: 1;
      }
      @media (max-width: 900px) {
        .side {
          width: min(280px, 86vw);
        }
      }
      @media (max-width: 600px) {
        .content {
          padding: 0.75rem 0.85rem 1.5rem;
        }
        .hide-sm {
          display: none;
        }
        .breadcrumb {
          padding: 0.5rem 0.85rem 0;
        }
      }
    `,
  ],
})
export class InterviewLayoutComponent implements AfterViewInit, OnDestroy {
  private readonly breakpoints = inject(BreakpointObserver);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly breadcrumbService = inject(BreadcrumbService);
  private readonly title = inject(Title);
  private navSub?: Subscription;

  @ViewChild('mainContent') mainContent?: ElementRef<HTMLElement>;
  @ViewChild('drawer') drawer?: MatSidenav;

  readonly sidenavOpen = signal(false);
  readonly pageTitle = signal('Interview Intelligence');

  readonly isHandset = toSignal(
    this.breakpoints.observe([Breakpoints.Handset, Breakpoints.TabletPortrait]).pipe(
      map((r) => r.matches)
    ),
    { initialValue: false }
  );

  readonly breadcrumbs = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      startWith(null),
      map(() => this.breadcrumbService.fromActivatedRoute(this.route))
    ),
    { initialValue: [] as MatBreadcrumbItem[] }
  );

  readonly nav: NavItem[] = [
    { path: '/app/interview', label: 'Overview', icon: 'dashboard', exact: true },
    { path: '/app/preparations', label: 'Preparations', icon: 'folder_special' },
    { path: '/app/practice', label: 'Practice', icon: 'edit_note' },
    { path: '/app/mock', label: 'Mock interview', icon: 'record_voice_over' },
    { path: '/app/learning', label: 'Learning', icon: 'psychology' },
  ];

  ngAfterViewInit(): void {
    this.navSub = this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(() => {
        this.updateDocumentTitle();
        // Defer focus so new view is painted
        queueMicrotask(() => this.focusMain());
      });
    this.updateDocumentTitle();
  }

  ngOnDestroy(): void {
    this.navSub?.unsubscribe();
  }

  trackCrumb(_index: number, crumb: MatBreadcrumbItem): string {
    return `${crumb.label}|${crumb.path || ''}`;
  }

  isActive(item: NavItem): boolean {
    const url = this.router.url.split('?')[0];
    if (item.exact) {
      return url === item.path;
    }
    return url === item.path || url.startsWith(item.path + '/');
  }

  onNavClick(): void {
    if (this.isHandset()) {
      this.sidenavOpen.set(false);
    }
  }

  focusMain(event?: Event): void {
    event?.preventDefault();
    const el = this.mainContent?.nativeElement;
    if (el) {
      el.focus({ preventScroll: false });
    }
  }

  private updateDocumentTitle(): void {
    const crumbs = this.breadcrumbService.fromActivatedRoute(this.route);
    const leaf = crumbs.length ? crumbs[crumbs.length - 1].label : 'Interview Intelligence';
    this.pageTitle.set(leaf);
    this.title.setTitle(`${leaf} · Interview Intelligence · AI Job Hunter`);
  }
}
