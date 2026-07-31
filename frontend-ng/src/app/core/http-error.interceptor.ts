import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { throwError, timer } from 'rxjs';
import { catchError, retry } from 'rxjs/operators';
import { ToastService } from './toast.service';

/**
 * Global HTTP error handling + selective retry.
 * Retries only idempotent GETs on transient network/server failures.
 */
export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);

  return next(req).pipe(
    retry({
      count: isIdempotentGet(req) ? 1 : 0,
      delay: (error, retryCount) => {
        if (!isTransient(error)) {
          return throwError(() => error);
        }
        return timer(retryCount * 400);
      },
    }),
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse) {
        notifyIfNeeded(toast, req, err);
      }
      return throwError(() => err);
    })
  );
};

function isIdempotentGet(req: HttpRequest<unknown>): boolean {
  if (req.method !== 'GET') {
    return false;
  }
  if (req.url.includes('/auth/')) {
    return false;
  }
  return true;
}

function isTransient(error: unknown): boolean {
  if (!(error instanceof HttpErrorResponse)) {
    return false;
  }
  return error.status === 0 || error.status === 502 || error.status === 503 || error.status === 504;
}

function notifyIfNeeded(
  toast: ToastService,
  req: HttpRequest<unknown>,
  err: HttpErrorResponse
): void {
  if (req.headers.get('X-Silent-Error') === '1') {
    return;
  }
  if (err.status === 401) {
    return;
  }
  const message = extractMessage(err);
  if (err.status === 0) {
    toast.error('Network error — check your connection and try again.');
    return;
  }
  if (err.status >= 500) {
    toast.error(message || 'Server error. Please try again later.');
    return;
  }
  if (err.status >= 400) {
    toast.error(message || `Request failed (${err.status}).`);
  }
}

function extractMessage(err: HttpErrorResponse): string {
  const body = err.error;
  if (typeof body === 'string' && body.trim()) {
    return body;
  }
  if (body && typeof body === 'object') {
    const problem = body as Record<string, unknown>;
    if (typeof problem['detail'] === 'string') {
      return problem['detail'];
    }
    if (typeof problem['title'] === 'string') {
      return problem['title'];
    }
    if (typeof problem['message'] === 'string') {
      return problem['message'];
    }
  }
  return err.message || '';
}
