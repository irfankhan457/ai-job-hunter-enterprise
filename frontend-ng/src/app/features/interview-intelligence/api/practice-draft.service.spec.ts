import { PracticeDraftService } from './practice-draft.service';

describe('PracticeDraftService', () => {
  let service: PracticeDraftService;

  beforeEach(() => {
    service = new PracticeDraftService();
    localStorage.clear();
  });

  it('saves and loads draft', () => {
    service.save('prep', 'q1', 'hello draft');
    const loaded = service.load('prep', 'q1');
    expect(loaded?.text).toBe('hello draft');
    expect(service.hasDraft('prep', 'q1')).toBeTrue();
  });

  it('clears draft', () => {
    service.save('prep', 'q1', 'x');
    service.clear('prep', 'q1');
    expect(service.load('prep', 'q1')).toBeNull();
    expect(service.hasDraft('prep', 'q1')).toBeFalse();
  });
});
