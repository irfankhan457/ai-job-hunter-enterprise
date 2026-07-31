import {
  displayName,
  packNotes,
  toListRow,
  toMetadataForm,
  toUpdateRequest,
  unpackNotes,
} from './prep-metadata.util';
import { PrepWorkspaceResponse } from './models/interview-intelligence.models';

describe('prep-metadata.util', () => {
  it('packs and unpacks priority in notes', () => {
    const packed = packNotes('HIGH', 'Bring portfolio');
    expect(packed.startsWith('priority:HIGH')).toBeTrue();
    const unpacked = unpackNotes(packed);
    expect(unpacked.priority).toBe('HIGH');
    expect(unpacked.notes).toBe('Bring portfolio');
  });

  it('defaults priority when notes plain', () => {
    const unpacked = unpackNotes('just notes');
    expect(unpacked.priority).toBe('MEDIUM');
    expect(unpacked.notes).toBe('just notes');
  });

  it('builds list row display fields', () => {
    const prep: PrepWorkspaceResponse = {
      id: 'id-1',
      profileId: 'p1',
      jobId: 'j1',
      status: 'READY',
      readinessScore: 42,
      jobTitle: 'SWE',
      jobCompany: 'Acme',
      companyContext: { name: 'Acme Inc', notes: 'priority:LOW\nnote' },
      interviewMeta: { type: 'VIDEO', scheduledAt: '2026-08-01T12:00:00Z' },
      updatedAt: '2026-07-01T00:00:00Z',
    };
    const row = toListRow(prep);
    expect(row.name).toContain('SWE');
    expect(row.company).toBe('Acme Inc');
    expect(row.role).toBe('SWE');
    expect(row.readiness).toBe(42);
    expect(displayName(prep)).toContain('Acme');
  });

  it('maps form to update request with expected date', () => {
    const req = toUpdateRequest({
      companyName: 'Beta',
      interviewType: 'ONSITE',
      notes: 'hello',
      priority: 'HIGH',
      expectedDate: '2026-09-15',
    });
    expect(req.companyContext?.name).toBe('Beta');
    expect(req.companyContext?.notes).toContain('priority:HIGH');
    expect(req.interviewMeta?.type).toBe('ONSITE');
    expect(req.interviewMeta?.scheduledAt).toContain('2026-09-15');
  });

  it('maps prep to metadata form', () => {
    const form = toMetadataForm({
      id: 'x',
      profileId: 'p',
      jobId: 'j',
      status: 'DRAFT',
      companyContext: { name: 'C', notes: 'priority:LOW\nN' },
      interviewMeta: { type: 'PHONE', scheduledAt: '2026-10-10T12:00:00.000Z' },
    });
    expect(form.priority).toBe('LOW');
    expect(form.notes).toBe('N');
    expect(form.interviewType).toBe('PHONE');
    expect(form.expectedDate).toBe('2026-10-10');
  });
});
