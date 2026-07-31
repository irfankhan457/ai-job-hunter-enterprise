import { Injectable } from '@angular/core';

export interface PracticeDraft {
  prepId: string;
  questionId: string;
  text: string;
  updatedAt: string;
}

const PREFIX = 'ii-practice-draft:';

/**
 * Client-side draft storage for practice answers (no backend draft API).
 */
@Injectable({ providedIn: 'root' })
export class PracticeDraftService {
  key(prepId: string, questionId: string): string {
    return `${PREFIX}${prepId}:${questionId}`;
  }

  load(prepId: string, questionId: string): PracticeDraft | null {
    try {
      const raw = localStorage.getItem(this.key(prepId, questionId));
      if (!raw) {
        return null;
      }
      const parsed = JSON.parse(raw) as PracticeDraft;
      if (!parsed?.text) {
        return null;
      }
      return parsed;
    } catch {
      return null;
    }
  }

  save(prepId: string, questionId: string, text: string): PracticeDraft {
    const draft: PracticeDraft = {
      prepId,
      questionId,
      text,
      updatedAt: new Date().toISOString(),
    };
    localStorage.setItem(this.key(prepId, questionId), JSON.stringify(draft));
    return draft;
  }

  clear(prepId: string, questionId: string): void {
    localStorage.removeItem(this.key(prepId, questionId));
  }

  hasDraft(prepId: string, questionId: string): boolean {
    const d = this.load(prepId, questionId);
    return !!d?.text?.trim();
  }
}
