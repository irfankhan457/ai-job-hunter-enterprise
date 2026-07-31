import { ChangeDetectionStrategy, Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found-page',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule],
  template: `
    <main class="wrap" role="main" aria-labelledby="nf-title">
      <mat-card appearance="outlined" class="card">
        <mat-card-content>
          <mat-icon class="icon" aria-hidden="true">search_off</mat-icon>
          <p class="code">404</p>
          <h1 id="nf-title">Page not found</h1>
          <p class="msg">
            The page you requested does not exist or was moved. Check the URL or return home.
          </p>
          <div class="actions">
            <a mat-flat-button color="primary" routerLink="/">Home</a>
            <a mat-stroked-button routerLink="/app">App dashboard</a>
            <a mat-stroked-button routerLink="/app/interview">Interview Intelligence</a>
          </div>
        </mat-card-content>
      </mat-card>
    </main>
  `,
  styles: [
    `
      .wrap {
        min-height: 70vh;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 1.5rem;
        background: #f8fafc;
      }
      .card {
        max-width: 32rem;
        width: 100%;
        text-align: center;
      }
      .icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        color: #94a3b8;
      }
      .code {
        margin: 0.5rem 0 0;
        font-size: 2.5rem;
        font-weight: 800;
        color: #0f172a;
        letter-spacing: -0.03em;
      }
      h1 {
        margin: 0.25rem 0 0;
        font-size: 1.25rem;
      }
      .msg {
        color: #64748b;
        line-height: 1.5;
        margin: 0.75rem 0 1.25rem;
      }
      .actions {
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        justify-content: center;
      }
    `,
  ],
})
export class NotFoundPage {}
