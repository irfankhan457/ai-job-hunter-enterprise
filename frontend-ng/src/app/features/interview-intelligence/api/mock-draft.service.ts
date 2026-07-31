import { Injectable } from '@angular/core';

export interface MockDraft {
  sessionId: string;
  mockItemId: string;
  text: string;
  updatedAt: string;
}

const PREFIX = 'ii-mock-draft:';

/** Client-side mock answer drafts (no backend draft API). */
@Injectable({ providedIn: 'root' })
export class MockDraftService {
  key(sessionId: string, mockItemId: string): string {
    return `${PREFIX}${sessionId}:${mockItemId}`;
  }

  load(sessionId: string, mockItemId: string): MockDraft | null {
    try {
      const raw = localStorage.getItem(this.key(sessionId, mockItemId));
      if (!raw) {
        return null;
      }
      return JSON.parse(raw) as MockDraft;
    } catch {
      return null;
    }
  }

  save(sessionId: string, mockItemId: string, text: string): MockDraft {
    const draft: MockDraft = {
      sessionId,
      mockItemId,
      text,
      updatedAt: new Date().toISOString(),
    };
    localStorage.setItem(this.key(sessionId, mockItemId), JSON.stringify(draft));
    return draft;
  }

  clear(sessionId: string, mockItemId: string): void {
    localStorage.removeItem(this.key(sessionId, mockItemId));
  }

  clearSession(sessionId: string): void {
    const prefix = `${PREFIX}${sessionId}:`;
    const keys: string[] = [];
    for (let i = 0; i < localStorage.length; i++) {
      const k = localStorage.key(i);
      if (k?.startsWith(prefix)) {
        keys.push(k);
      }
    }
    keys.forEach((k) => localStorage.removeItem(k));
  }
}
