import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { apiFetch } from "@/shared/api/client";

type Job = {
  id: string;
  title: string;
  company: string;
  location: string | null;
  remoteAllowed: boolean;
  description: string;
};

type Page<T> = { content: T[]; totalElements: number };

type Source = {
  id: string;
  name: string;
  type: string;
  status: string;
  configJson: string;
  lastSyncedAt: string | null;
  lastError: string | null;
  lastImportCount: number | null;
};

export function JobsPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState("");
  const [manual, setManual] = useState({
    title: "",
    company: "",
    location: "",
    remoteAllowed: true,
    description: "",
    skillsText: "",
  });
  const [importJson, setImportJson] = useState(
    JSON.stringify(
      {
        jobs: [
          {
            title: "Senior Java Engineer",
            company: "Example Corp",
            location: "Remote",
            remote: true,
            description: "Build Spring Boot services with PostgreSQL and Kafka.",
            skills: "Java, Spring Boot, PostgreSQL, Kafka",
          },
        ],
      },
      null,
      2
    )
  );
  const [sourceForm, setSourceForm] = useState({
    name: "",
    type: "RSS_FEED",
    url: "",
  });
  const [message, setMessage] = useState<string | null>(null);

  const jobs = useQuery({
    queryKey: ["jobs", q],
    queryFn: () =>
      apiFetch<Page<Job>>(`/api/v1/jobs?size=50${q ? `&q=${encodeURIComponent(q)}` : ""}`),
  });

  const sources = useQuery({
    queryKey: ["job-sources"],
    queryFn: () => apiFetch<Source[]>("/api/v1/jobs/sources"),
  });

  const createJob = useMutation({
    mutationFn: () =>
      apiFetch<Job>("/api/v1/jobs", {
        method: "POST",
        body: JSON.stringify({
          ...manual,
          employmentType: "FULL_TIME",
          seniority: "SENIOR",
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["jobs"] });
      setMessage("Job created");
      setManual({ title: "", company: "", location: "", remoteAllowed: true, description: "", skillsText: "" });
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const importJobs = useMutation({
    mutationFn: () =>
      apiFetch<{ created: number; updated: number; skipped: number }>("/api/v1/jobs/import", {
        method: "POST",
        body: JSON.stringify({ format: "json", content: importJson }),
      }),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ["jobs"] });
      setMessage(`Import complete: ${data.created} created, ${data.updated} updated, ${data.skipped} skipped`);
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const createSource = useMutation({
    mutationFn: () =>
      apiFetch<Source>("/api/v1/jobs/sources", {
        method: "POST",
        body: JSON.stringify({
          name: sourceForm.name,
          type: sourceForm.type,
          configJson: JSON.stringify({ url: sourceForm.url }),
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["job-sources"] });
      setSourceForm({ name: "", type: "RSS_FEED", url: "" });
      setMessage("Job source created");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const syncSource = useMutation({
    mutationFn: (id: string) =>
      apiFetch<{ created: number; updated: number; skipped: number }>(`/api/v1/jobs/sources/${id}/sync`, {
        method: "POST",
      }),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ["jobs"] });
      queryClient.invalidateQueries({ queryKey: ["job-sources"] });
      setMessage(`Sync complete: ${data.created} created, ${data.updated} updated, ${data.skipped} skipped`);
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const deleteSource = useMutation({
    mutationFn: (id: string) => apiFetch<void>(`/api/v1/jobs/sources/${id}`, { method: "DELETE" }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["job-sources"] });
      setMessage("Source deleted");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold">Jobs</h1>
        <p className="mt-1 text-slate-500">Browse tenant job postings and import from JSON/CSV/feeds.</p>
      </header>

      <div className="card p-4">
        <input
          className="input"
          placeholder="Search title, company, description..."
          value={q}
          onChange={(e) => setQ(e.target.value)}
        />
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <div className="card space-y-3 p-6">
          <h2 className="text-lg font-semibold">Create job</h2>
          {(["title", "company", "location", "skillsText"] as const).map((field) => (
            <div key={field}>
              <label className="label capitalize">{field}</label>
              <input
                className="input"
                value={manual[field] as string}
                onChange={(e) => setManual({ ...manual, [field]: e.target.value })}
              />
            </div>
          ))}
          <div>
            <label className="label">Description</label>
            <textarea
              className="input min-h-28"
              value={manual.description}
              onChange={(e) => setManual({ ...manual, description: e.target.value })}
            />
          </div>
          <label className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              checked={manual.remoteAllowed}
              onChange={(e) => setManual({ ...manual, remoteAllowed: e.target.checked })}
            />
            Remote allowed
          </label>
          <button className="btn-primary" onClick={() => createJob.mutate()} disabled={createJob.isPending}>
            Create job
          </button>
        </div>

        <div className="card space-y-3 p-6">
          <h2 className="text-lg font-semibold">Import JSON</h2>
          <textarea className="input min-h-64 font-mono text-xs" value={importJson} onChange={(e) => setImportJson(e.target.value)} />
          <button className="btn-secondary" onClick={() => importJobs.mutate()} disabled={importJobs.isPending}>
            Import jobs
          </button>
        </div>
      </div>

      <div className="card space-y-4 p-6">
        <h2 className="text-lg font-semibold">Feed sources</h2>
        <div className="grid gap-3 md:grid-cols-3">
          <input
            className="input"
            placeholder="Source name"
            value={sourceForm.name}
            onChange={(e) => setSourceForm({ ...sourceForm, name: e.target.value })}
          />
          <select
            className="input"
            value={sourceForm.type}
            onChange={(e) => setSourceForm({ ...sourceForm, type: e.target.value })}
          >
            <option value="RSS_FEED">RSS_FEED</option>
            <option value="JSON_FEED">JSON_FEED</option>
          </select>
          <input
            className="input"
            placeholder="https://example.com/jobs.rss"
            value={sourceForm.url}
            onChange={(e) => setSourceForm({ ...sourceForm, url: e.target.value })}
          />
        </div>
        <button className="btn-primary" onClick={() => createSource.mutate()} disabled={createSource.isPending}>
          Add source
        </button>
        <ul className="space-y-3">
          {(sources.data || []).map((source) => (
            <li key={source.id} className="rounded-xl border border-slate-200 p-4 text-sm">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <div className="font-semibold">{source.name}</div>
                  <div className="text-slate-500">
                    {source.type} · {source.status}
                    {source.lastImportCount != null ? ` · last import ${source.lastImportCount}` : ""}
                  </div>
                  {source.lastError && <div className="mt-1 text-red-600">{source.lastError}</div>}
                </div>
                <div className="flex gap-2">
                  {(source.type === "RSS_FEED" || source.type === "JSON_FEED") && (
                    <button className="btn-secondary" onClick={() => syncSource.mutate(source.id)} disabled={syncSource.isPending}>
                      Sync
                    </button>
                  )}
                  <button className="btn-secondary" onClick={() => deleteSource.mutate(source.id)} disabled={deleteSource.isPending}>
                    Delete
                  </button>
                </div>
              </div>
            </li>
          ))}
        </ul>
      </div>

      {message && <p className="text-sm text-slate-600">{message}</p>}

      <div className="space-y-3">
        {(jobs.data?.content || []).map((job) => (
          <article key={job.id} className="card p-5">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <h3 className="text-lg font-semibold">{job.title}</h3>
                <p className="text-sm text-slate-500">
                  {job.company}
                  {job.location ? ` · ${job.location}` : ""}
                  {job.remoteAllowed ? " · Remote" : ""}
                </p>
              </div>
            </div>
            <p className="mt-3 line-clamp-3 text-sm text-slate-600">{job.description}</p>
          </article>
        ))}
        {!jobs.data?.content?.length && (
          <p className="text-sm text-slate-500">No jobs yet. Create or import postings to get started.</p>
        )}
      </div>
    </div>
  );
}
