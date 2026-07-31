import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private refreshing = false;

  /** Absolute or same-origin URL for an API path (e.g. `/api/v1/...`). */
  url(path: string): string {
    const base = environment.apiBaseUrl.replace(/\/$/, '');
    const normalized = path.startsWith('/') ? path : `/${path}`;
    return `${base}${normalized}`;
  }

  get<T>(path: string, auth = true): Observable<T> {
    return this.request<T>('GET', path, undefined, auth);
  }

  post<T>(path: string, body?: unknown, auth = true): Observable<T> {
    return this.request<T>('POST', path, body, auth);
  }

  put<T>(path: string, body?: unknown, auth = true): Observable<T> {
    return this.request<T>('PUT', path, body, auth);
  }

  patch<T>(path: string, body?: unknown, auth = true): Observable<T> {
    return this.request<T>('PATCH', path, body, auth);
  }

  delete<T>(path: string, auth = true): Observable<T> {
    return this.request<T>('DELETE', path, undefined, auth);
  }

  private request<T>(method: string, path: string, body?: unknown, auth = true): Observable<T> {
    let headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    if (auth && this.auth.accessToken) {
      headers = headers.set('Authorization', `Bearer ${this.auth.accessToken}`);
    }
    return this.http
      .request<T>(method, this.url(path), { body, headers })
      .pipe(
        catchError((err) => {
          if (err.status === 401 && auth && this.auth.refreshToken && !this.refreshing) {
            this.refreshing = true;
            return this.auth.refresh().pipe(
              switchMap(() => {
                this.refreshing = false;
                return this.request<T>(method, path, body, auth);
              }),
              catchError((refreshErr) => {
                this.refreshing = false;
                this.auth.clear();
                return throwError(() => refreshErr);
              })
            );
          }
          return throwError(() => err);
        })
      );
  }
}
