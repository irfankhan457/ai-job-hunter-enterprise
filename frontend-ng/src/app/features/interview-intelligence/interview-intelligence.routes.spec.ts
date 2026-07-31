import { INTERVIEW_INTELLIGENCE_ROUTES } from './interview-intelligence.routes';

function collectPaths(routes: typeof INTERVIEW_INTELLIGENCE_ROUTES, prefix = ''): string[] {
  const out: string[] = [];
  for (const r of routes) {
    const path = [prefix, r.path || ''].filter(Boolean).join('/');
    if (r.loadComponent || r.component) {
      out.push(path || '');
    }
    if (r.children) {
      out.push(...collectPaths(r.children as typeof INTERVIEW_INTELLIGENCE_ROUTES, path));
    }
    if (r.redirectTo != null) {
      out.push(`${path}->${r.redirectTo}`);
    }
  }
  return out;
}

describe('INTERVIEW_INTELLIGENCE_ROUTES', () => {
  it('should define layout parent with lazy feature children', () => {
    expect(INTERVIEW_INTELLIGENCE_ROUTES.length).toBe(1);
    const parent = INTERVIEW_INTELLIGENCE_ROUTES[0];
    expect(parent.path).toBe('');
    expect(parent.component).toBeTruthy();
    const paths = parent.children?.map((c) => c.path) ?? [];
    expect(paths).toContain('interview');
    expect(paths).toContain('preparations');
    expect(paths).toContain('practice');
    expect(paths).toContain('mock');
    expect(paths).toContain('learning');
  });

  it('should lazy-load interview home via loadComponent', () => {
    const home = INTERVIEW_INTELLIGENCE_ROUTES[0].children?.find((c) => c.path === 'interview');
    expect(home?.loadComponent).toBeTruthy();
  });

  it('should nest preparations routes with loadComponent', () => {
    const prep = INTERVIEW_INTELLIGENCE_ROUTES[0].children?.find((c) => c.path === 'preparations');
    expect(prep?.children?.map((c) => c.path)).toEqual(['', 'new', ':id']);
    expect(prep?.children?.every((c) => !!c.loadComponent)).toBeTrue();
  });

  it('should nest practice routes', () => {
    const practice = INTERVIEW_INTELLIGENCE_ROUTES[0].children?.find((c) => c.path === 'practice');
    expect(practice?.children?.map((c) => c.path)).toEqual(['', ':prepId/:questionId', ':prepId']);
  });

  it('should nest mock routes', () => {
    const mock = INTERVIEW_INTELLIGENCE_ROUTES[0].children?.find((c) => c.path === 'mock');
    expect(mock?.children?.map((c) => c.path)).toEqual(['', 'new', 'history', 'session/:sessionId']);
  });

  it('should redirect empty II path to interview overview', () => {
    const redirect = INTERVIEW_INTELLIGENCE_ROUTES[0].children?.find(
      (c) => c.path === '' && c.redirectTo === 'interview'
    );
    expect(redirect).toBeTruthy();
  });

  it('should expose deep-link paths for regression', () => {
    const paths = collectPaths(INTERVIEW_INTELLIGENCE_ROUTES);
    expect(paths.some((p) => p.includes('preparations/:id'))).toBeTrue();
    expect(paths.some((p) => p.includes('practice/:prepId/:questionId'))).toBeTrue();
    expect(paths.some((p) => p.includes('mock/session/:sessionId'))).toBeTrue();
    expect(paths.some((p) => p.includes('learning'))).toBeTrue();
  });
});
