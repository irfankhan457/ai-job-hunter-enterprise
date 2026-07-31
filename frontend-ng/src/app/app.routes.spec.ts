import { routes } from './app.routes';

describe('app routes polish', () => {
  it('should lazy-load Interview Intelligence feature', () => {
    const app = routes.find((r) => r.path === 'app');
    const lazy = app?.children?.find((c) => !!c.loadChildren);
    expect(lazy).toBeTruthy();
  });

  it('should provide authenticated and public 404 handlers', () => {
    const app = routes.find((r) => r.path === 'app');
    const app404 = app?.children?.find((c) => c.path === '**');
    expect(app404?.loadComponent).toBeTruthy();
    const public404 = routes.find((r) => r.path === '**');
    expect(public404?.loadComponent).toBeTruthy();
  });

  it('should deep-link redirect feature aliases into /app', () => {
    const aliases = ['interview', 'preparations', 'practice', 'mock', 'learning'];
    for (const a of aliases) {
      const r = routes.find((x) => x.path === a);
      expect(r?.redirectTo).toBe(`app/${a}`);
    }
  });
});
