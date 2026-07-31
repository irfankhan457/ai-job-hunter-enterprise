import {
  CompanyContextDto,
  InterviewMetaDto,
  PrepWorkspaceResponse,
  PrepWorkspaceSummaryResponse,
  UpdatePrepMetadataRequest,
} from './models/interview-intelligence.models';

/** Priority is not a first-class API field; round-tripped via company notes prefix. */
const PRIORITY_PREFIX = 'priority:';

export type PrepPriority = 'LOW' | 'MEDIUM' | 'HIGH';

export interface PrepMetadataFormModel {
  companyName: string;
  interviewType: string;
  notes: string;
  priority: PrepPriority;
  expectedDate: string; // yyyy-MM-dd for date input
}

export interface PrepListRow {
  id: string;
  name: string;
  company: string;
  role: string;
  status: string;
  readiness: number;
  lastUpdated: string | null;
  profileId: string;
  jobId: string;
  aiStatus?: string | null;
}

export function unpackNotes(raw: string | null | undefined): {
  priority: PrepPriority;
  notes: string;
} {
  if (!raw) {
    return { priority: 'MEDIUM', notes: '' };
  }
  const match = raw.match(/^priority:(LOW|MEDIUM|HIGH)\n?([\s\S]*)$/i);
  if (match) {
    return {
      priority: match[1].toUpperCase() as PrepPriority,
      notes: match[2] ?? '',
    };
  }
  return { priority: 'MEDIUM', notes: raw };
}

export function packNotes(priority: PrepPriority, notes: string): string {
  const body = notes?.trim() ?? '';
  return `${PRIORITY_PREFIX}${priority}\n${body}`;
}

export function toMetadataForm(prep: PrepWorkspaceResponse): PrepMetadataFormModel {
  const { priority, notes } = unpackNotes(prep.companyContext?.notes);
  const scheduled = prep.interviewMeta?.scheduledAt;
  let expectedDate = '';
  if (scheduled) {
    const d = new Date(scheduled);
    if (!Number.isNaN(d.getTime())) {
      expectedDate = d.toISOString().slice(0, 10);
    }
  }
  return {
    companyName: prep.companyContext?.name ?? prep.jobCompany ?? '',
    interviewType: prep.interviewMeta?.type ?? '',
    notes,
    priority,
    expectedDate,
  };
}

export function toUpdateRequest(form: PrepMetadataFormModel): UpdatePrepMetadataRequest {
  const companyContext: CompanyContextDto = {
    name: form.companyName?.trim() || null,
    notes: packNotes(form.priority || 'MEDIUM', form.notes || ''),
  };
  let scheduledAt: string | null = null;
  if (form.expectedDate) {
    scheduledAt = new Date(`${form.expectedDate}T12:00:00.000Z`).toISOString();
  }
  const interviewMeta: InterviewMetaDto = {
    type: form.interviewType?.trim() || null,
    scheduledAt,
  };
  return { companyContext, interviewMeta };
}

export function displayName(prep: PrepWorkspaceResponse): string {
  const role = prep.jobTitle?.trim();
  const company = prep.companyContext?.name?.trim() || prep.jobCompany?.trim();
  if (role && company) {
    return `${role} @ ${company}`;
  }
  return role || company || prep.profileDisplayName || 'Preparation';
}

export function toListRow(prep: PrepWorkspaceResponse): PrepListRow {
  return {
    id: prep.id,
    name: displayName(prep),
    company: prep.companyContext?.name?.trim() || prep.jobCompany || '—',
    role: prep.jobTitle || '—',
    status: prep.status || '—',
    readiness: typeof prep.readinessScore === 'number' ? prep.readinessScore : 0,
    lastUpdated: prep.updatedAt ?? null,
    profileId: prep.profileId,
    jobId: prep.jobId,
    aiStatus: prep.aiStatus,
  };
}

export function summaryFallbackRow(s: PrepWorkspaceSummaryResponse): PrepListRow {
  return {
    id: s.id,
    name: `Prep ${s.id.slice(0, 8)}…`,
    company: '—',
    role: '—',
    status: s.status || '—',
    readiness: typeof s.readinessScore === 'number' ? s.readinessScore : 0,
    lastUpdated: s.updatedAt ?? null,
    profileId: s.profileId,
    jobId: s.jobId,
    aiStatus: s.aiStatus,
  };
}
