import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { apiFetch } from "@/shared/api/client";

type Application = {
  id: string;
  jobId: string;
  stage: string;
  notes: string | null;
  jobTitle: string | null;
  company: string | null;
};

type Match = { jobId: string; jobTitle: string | null; company: string | null; score: number };

const STAGES = ["SAVED", "PREPARING", "APPLIED", "INTERVIEW", "OFFER", "REJECTED", "WITHDRAWN"];

export function ApplicationsPage() {
  const queryClient = useQueryClient();
  const apps = useQuery({
    queryKey: ["applications"],
    queryFn: () => apiFetch<Application[]>("/api/v1/applications"),
  });
  const matches = useQuery({
    queryKey: ["matches"],
    queryFn: () => apiFetch<Match[]>("/api/v1/matches"),
  });

  const create = useMutation({
    mutationFn: (jobId: string) =>
      apiFetch("/api/v1/applications", {
        method: "POST",
        body: JSON.stringify({ jobId, notes: "Created from matches" }),
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["applications"] }),
  });

  const transition = useMutation({
    mutationFn: ({ id, stage }: { id: string; stage: string }) =>
      apiFetch(`/api/v1/applications/${id}/transition`, {
        method: "POST",
        body: JSON.stringify({ stage }),
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["applications"] }),
  });

  const byStage = STAGES.map((stage) => ({
    stage,
    items: (apps.data || []).filter((a) => a.stage === stage),
  }));

  const existingJobIds = new Set((apps.data || []).map((a) => a.jobId));

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold">Applications</h1>
        <p className="mt-1 text-slate-500">Kanban tracker with audited stage transitions.</p>
      </header>

      <div className="card p-5">
        <h2 className="font-semibold">Create from top matches</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          {(matches.data || [])
            .filter((m) => !existingJobIds.has(m.jobId))
            .slice(0, 5)
            .map((m) => (
              <button
                key={m.jobId}
                className="btn-secondary"
                onClick={() => create.mutate(m.jobId)}
                disabled={create.isPending}
              >
                {m.jobTitle || "Job"} · {m.score.toFixed(0)}
              </button>
            ))}
          {!matches.data?.length && <p className="text-sm text-slate-500">Run matching first to seed applications.</p>}
        </div>
      </div>

      <div className="grid gap-4 xl:grid-cols-4">
        {byStage.map((column) => (
          <div key={column.stage} className="card p-4">
            <div className="mb-3 flex items-center justify-between">
              <h3 className="text-sm font-semibold tracking-wide text-slate-600">{column.stage}</h3>
              <span className="rounded-full bg-slate-100 px-2 py-0.5 text-xs">{column.items.length}</span>
            </div>
            <div className="space-y-3">
              {column.items.map((app) => (
                <div key={app.id} className="rounded-xl border border-slate-200 bg-slate-50 p-3">
                  <div className="font-medium">{app.jobTitle || "Job"}</div>
                  <div className="text-xs text-slate-500">{app.company}</div>
                  <select
                    className="input mt-2 text-xs"
                    value={app.stage}
                    onChange={(e) => transition.mutate({ id: app.id, stage: e.target.value })}
                  >
                    {STAGES.map((s) => (
                      <option key={s} value={s}>
                        {s}
                      </option>
                    ))}
                  </select>
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
