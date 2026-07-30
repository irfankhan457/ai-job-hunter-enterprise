import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface AuthUser {
  id: string;
  tenantId: string;
  email: string;
  fullName: string;
  roles: string[];
  organizationName: string;
  organizationSlug: string;
  planCode: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
}

const STORAGE_KEY = 'aijh-auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly state = signal<{
    accessToken: string | null;
    refreshToken: string | null;
    user: AuthUser | null;
  }>(this.load());

  get accessToken(): string | null {
    return this.state().accessToken;
  }

  get refreshToken(): string | null {
    return this.state().refreshToken;
  }

  get user(): AuthUser | null {
    return this.state().user;
  }

  get isAuthenticated(): boolean {
    return !!this.state().accessToken;
  }

  register(payload: {
    organizationName: string;
    organizationSlug: string;
    fullName: string;
    email: string;
    password: string;
  }): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/v1/auth/register', payload)
      .pipe(tap((res) => this.persist(res)));
  }

  login(payload: { email: string; password: string }): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/v1/auth/login', payload)
      .pipe(tap((res) => this.persist(res)));
  }

  refresh(): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/v1/auth/refresh', { refreshToken: this.refreshToken })
      .pipe(tap((res) => this.persist(res)));
  }

  logout(): void {
    const token = this.refreshToken;
    if (token) {
      this.http.post('/api/v1/auth/logout', { refreshToken: token }).subscribe({ error: () => undefined });
    }
    this.clear();
  }

  clear(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.state.set({ accessToken: null, refreshToken: null, user: null });
  }

  private persist(res: AuthResponse): void {
    const next = {
      accessToken: res.accessToken,
      refreshToken: res.refreshToken,
      user: res.user,
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
    this.state.set(next);
  }

  private load() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        return { accessToken: null, refreshToken: null, user: null };
      }
      return JSON.parse(raw);
    } catch {
      return { accessToken: null, refreshToken: null, user: null };
    }
  }
}
