import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, MatButtonModule, MatCardModule],
  template: `
    <div class="wrap">
      <div>
        <p class="eyebrow">Commercial SaaS · Java 24 · Spring Boot 4 · Angular 20</p>
        <h1>AI Job Hunter Enterprise</h1>
        <p class="lead">
          Multi-tenant job discovery, deterministic matching, application tracking, and Spring AI–powered
          document generation for production SaaS.
        </p>
        <div class="actions">
          <a mat-flat-button color="primary" routerLink="/register">Start free organization</a>
          <a mat-stroked-button routerLink="/login">Sign in</a>
        </div>
      </div>
      <mat-card>
        <mat-card-content>
          <ul>
            <li><strong>JWT security & multi-tenancy</strong> — Spring Security, RBAC, shared-schema isolation.</li>
            <li><strong>Job ingestion</strong> — Manual, CSV/JSON, RSS and JSON feeds.</li>
            <li><strong>Spring AI studio</strong> — Provider-abstracted xAI (Grok) via OpenAI-compatible API.</li>
          </ul>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [
    `
      .wrap { max-width: 1100px; margin: 0 auto; padding: 4rem 1.5rem; display: grid; gap: 2rem; grid-template-columns: 1.2fr 1fr; align-items: center; }
      .eyebrow { color: #2563eb; font-weight: 600; text-transform: uppercase; letter-spacing: 0.08em; font-size: 0.8rem; }
      h1 { font-size: 2.75rem; margin: 0.5rem 0 1rem; line-height: 1.1; }
      .lead { color: #475569; font-size: 1.1rem; }
      .actions { display: flex; gap: 0.75rem; margin-top: 1.5rem; flex-wrap: wrap; }
      ul { margin: 0; padding-left: 1.1rem; display: grid; gap: 1rem; color: #334155; }
      @media (max-width: 900px) { .wrap { grid-template-columns: 1fr; } }
    `,
  ],
})
export class LandingComponent {}
