import { Injectable } from '@angular/core';
import { ActivatedRoute, Data } from '@angular/router';

export interface MatBreadcrumbItem {
  label: string;
  path?: string;
}

@Injectable({ providedIn: 'root' })
export class BreadcrumbService {
  /**
   * Walks the activated route tree and collects `data.breadcrumb` entries.
   */
  fromActivatedRoute(root: ActivatedRoute): MatBreadcrumbItem[] {
    const items: MatBreadcrumbItem[] = [
      { label: 'Interview Intelligence', path: '/app/interview' },
    ];
    let current: ActivatedRoute | null = root;
    while (current) {
      const data: Data = current.snapshot.data;
      const label = data['breadcrumb'] as string | undefined;
      if (label) {
        const url = this.urlOf(current);
        items.push({ label, path: url });
      }
      current = current.firstChild;
    }
    // De-duplicate consecutive labels
    return items.filter((item, index, arr) => index === 0 || item.label !== arr[index - 1].label);
  }

  private urlOf(route: ActivatedRoute): string {
    const segments: string[] = [];
    let current: ActivatedRoute | null = route.root;
    while (current) {
      if (current.snapshot.url.length) {
        segments.push(...current.snapshot.url.map((s) => s.path));
      }
      current = current.firstChild;
    }
    return '/' + segments.join('/');
  }
}
