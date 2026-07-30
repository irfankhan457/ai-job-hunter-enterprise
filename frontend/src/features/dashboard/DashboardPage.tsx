import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/shared/api/client";
import { Link } from "react-router-dom";

type Pipeline = { countsByStage: Record<string, number> };
type Notification = { id: string; title: string; read: boolean; createdAt: string };

export function DashboardPage() {
  const pipeline = useQuery({
    queryKey: ["pipeline"],
    queryFn: () => apiFetch<Pipeline>("/api/v1/applications/pipeline"),
  });
  const notifications = useQuery({
    queryKey: ["notifications"],
    queryFn: () => apiFetch<Notification[]>("/api/v1/notifications"),
  });
  const matches = useQuery({
    queryKey: ["matches"],
    queryFn: () => apiFetch<Array<{ id: string; score: number }>>("/api/v1/matches"),
  });

  const counts = pipeline.data?.countsByStage || {};
  const topScore = matches.data?.[0]?.score;

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight">Dashboard</h1>
        <p className="mt-1 text-slate-500">Pipeline health, matches, and recent activity.</p>
      </header>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {["SAVED", "APPLIED", "INTERVIEW", "OFFER"].map((stage) => (
          <div key={stage} className="card p-5">
            <div className="text-xs font-semibold uppercase tracking-wide text-slate-500">{stage}</div>
            <div className="mt-2 text-3xl font-bold">{counts[stage] ?? 0}</div>
          </div>
        ))}
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <div className="card p-6">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-semibold">Matching</h2>
            <Link to="/app/matches" className="text-sm font-semibold text-brand-600">
              View matches
            </Link>
          </div>
          <p className="mt-3 text-slate-600">
            {matches.data?.length
              ? `${matches.data.length} ranked matches · top score ${topScore?.toFixed(1)}`
              : "No matches yet. Import jobs and run matching."}
          </p>
          <div className="mt-4 flex gap-2">
            <Link to="/app/jobs" className="btn-secondary">
              Manage jobs
            </Link>
            <Link to="/app/matches" className="btn-primary">
              Run matches
            </Link>
          </div>
        </div>

        <div className="card p-6">
          <h2 className="text-lg font-semibold">Recent notifications</h2>
          <ul className="mt-4 space-y-3">
            {(notifications.data || []).slice(0, 5).map((n) => (
              <li key={n.id} className="rounded-xl bg-slate-50 px-3 py-2 text-sm">
                <div className={n.read ? "text-slate-500" : "font-medium text-slate-900"}>{n.title}</div>
              </li>
            ))}
            {!notifications.data?.length && (
              <li className="text-sm text-slate-500">No notifications yet.</li>
            )}
          </ul>
        </div>
      </div>
    </div>
  );
}
