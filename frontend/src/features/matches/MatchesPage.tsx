import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { apiFetch } from "@/shared/api/client";

type Match = {
  id: string;
  jobId: string;
  score: number;
  explanation: string;
  scoreBreakdown: string;
  status: string;
  jobTitle: string | null;
  company: string | null;
  location: string | null;
  remoteAllowed: boolean | null;
};

export function MatchesPage() {
  const queryClient = useQueryClient();
  const matches = useQuery({
    queryKey: ["matches"],
    queryFn: () => apiFetch<Match[]>("/api/v1/matches"),
  });

  const run = useMutation({
    mutationFn: () =>
      apiFetch<{ matchCount: number }>("/api/v1/matches/run", {
        method: "POST",
        body: JSON.stringify({ minScore: 0, includeLlmExplanation: false }),
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["matches"] }),
  });

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-3xl font-bold">Matches</h1>
          <p className="mt-1 text-slate-500">Deterministic weighted scoring against active job postings.</p>
        </div>
        <button className="btn-primary" onClick={() => run.mutate()} disabled={run.isPending}>
          {run.isPending ? "Scoring..." : "Run matching"}
        </button>
      </header>

      <div className="space-y-3">
        {(matches.data || []).map((match) => (
          <article key={match.id} className="card p-5">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <h3 className="text-lg font-semibold">{match.jobTitle || "Job"}</h3>
                <p className="text-sm text-slate-500">
                  {match.company}
                  {match.location ? ` · ${match.location}` : ""}
                  {match.remoteAllowed ? " · Remote" : ""}
                </p>
              </div>
              <div className="rounded-full bg-brand-50 px-3 py-1 text-sm font-semibold text-brand-700">
                {match.score.toFixed(1)}
              </div>
            </div>
            <p className="mt-3 whitespace-pre-wrap text-sm text-slate-600">{match.explanation}</p>
            <p className="mt-2 text-xs text-slate-400">{match.scoreBreakdown}</p>
          </article>
        ))}
        {!matches.data?.length && (
          <p className="text-sm text-slate-500">No matches yet. Ensure profile and jobs exist, then run matching.</p>
        )}
      </div>
    </div>
  );
}
