import { MockDraftService } from './mock-draft.service';

describe('MockDraftService', () => {
  let service: MockDraftService;

  beforeEach(() => {
    service = new MockDraftService();
    localStorage.clear();
  });

  it('saves and loads draft', () => {
    service.save('sid', 'item1', 'answer text');
    expect(service.load('sid', 'item1')?.text).toBe('answer text');
  });

  it('clears session drafts', () => {
    service.save('sid', 'a', '1');
    service.save('sid', 'b', '2');
    service.clearSession('sid');
    expect(service.load('sid', 'a')).toBeNull();
    expect(service.load('sid', 'b')).toBeNull();
  });
});
