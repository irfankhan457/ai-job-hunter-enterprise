import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { apiFetch } from "@/shared/api/client";

type Profile = { id: string; headline: string | null; summary: string | null; resumeText: string | null; skills: { name: string }[] };
type Job = { id: string; title: string; company: string; description: string; skillsText: string | null };
type Page<T> = { content: T[] };
type Doc = {
  id: string;
  type: string;
  status: string;
  content: string;
  version: number;
  createdAt: string;
};

export function AiStudioPage() {
  const queryClient = useQueryClient();
  const [jobId, setJobId] = useState("");
  const [instructions, setInstructions] = useState("Emphasize backend architecture and leadership.");
  const [message, setMessage] = useState<string | null>(null);

  const profile = useQuery({
    queryKey: ["profile"],
    queryFn: () => apiFetch<Profile>("/api/v1/profiles/me"),
  });
  const jobs = useQuery({
    queryKey: ["jobs-ai"],
    queryFn: () => apiFetch<Page<Job>>("/api/v1/jobs?size=50"),
  });
  const docs = useQuery({
    queryKey: ["ai-docs"],
    queryFn: () => apiFetch<Doc[]>("/api/v1/ai/documents"),
  });
  const usage = useQuery({
    queryKey: ["ai-usage"],
    queryFn: () => apiFetch<{ tokensUsedThisMonth: number }>("/api/v1/ai/usage"),
  });

  const selectedJob = (jobs.data?.content || []).find((j) => j.id === jobId);

  function buildPayload() {
    if (!profile.data || !selectedJob) {
      throw new Error("Select a job and ensure profile exists");
    }
    const skills = (profile.data.skills || []).map((s) => s.name).join(", ");
    return {
      profileId: profile.data.id,
      jobId: selectedJob.id,
      profileContext: `Headline: ${profile.data.headline || ""}\nSummary: ${profile.data.summary || ""}\nSkills: ${skills}\nResume:\n${profile.data.resumeText || ""}`,
      jobContext: `${selectedJob.title} at ${selectedJob.company}\nSkills: ${selectedJob.skillsText || ""}\n${selectedJob.description}`,
      instructions,
    };
  }

  const generateResume = useMutation({
    mutationFn: () =>
      apiFetch<Doc>("/api/v1/ai/resume/tailor", {
        method: "POST",
        body: JSON.stringify(buildPayload()),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["ai-docs"] });
      queryClient.invalidateQueries({ queryKey: ["ai-usage"] });
      setMessage("Tailored resume draft generated");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const generateCover = useMutation({
    mutationFn: () =>
      apiFetch<Doc>("/api/v1/ai/cover-letter", {
        method: "POST",
        body: JSON.stringify(buildPayload()),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["ai-docs"] });
      queryClient.invalidateQueries({ queryKey: ["ai-usage"] });
      setMessage("Cover letter draft generated");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const accept = useMutation({
    mutationFn: (id: string) =>
      apiFetch(`/api/v1/ai/documents/${id}/accept`, { method: "POST" }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["ai-docs"] }),
  });

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold">AI Studio</h1>
        <p className="mt-1 text-slate-500">
          Provider-abstracted generation via xAI. Documents stay drafts until you accept them.
        </p>
        <p className="mt-2 text-sm text-slate-500">
          Tokens used this month: {usage.data?.tokensUsedThisMonth ?? "—"}
        </p>
      </header>

      <div className="card space-y-4 p-6">
        <div>
          <label className="label">Target job</label>
          <select className="input" value={jobId} onChange={(e) => setJobId(e.target.value)}>
            <option value="">Select a job</option>
            {(jobs.data?.content || []).map((job) => (
              <option key={job.id} value={job.id}>
                {job.title} · {job.company}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label className="label">Instructions</label>
          <textarea className="input min-h-24" value={instructions} onChange={(e) => setInstructions(e.target.value)} />
        </div>
        {message && <p className="text-sm text-slate-600">{message}</p>}
        <div className="flex flex-wrap gap-3">
          <button className="btn-primary" disabled={!jobId || generateResume.isPending} onClick={() => generateResume.mutate()}>
            Tailor resume
          </button>
          <button className="btn-secondary" disabled={!jobId || generateCover.isPending} onClick={() => generateCover.mutate()}>
            Generate cover letter
          </button>
        </div>
      </div>

      <div className="space-y-4">
        {(docs.data || []).map((doc) => (
          <article key={doc.id} className="card p-5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <h3 className="font-semibold">
                  {doc.type} · v{doc.version}
                </h3>
                <p className="text-xs text-slate-500">
                  {doc.status} · {new Date(doc.createdAt).toLocaleString()}
                </p>
              </div>
              {doc.status === "DRAFT" && (
                <button className="btn-primary" onClick={() => accept.mutate(doc.id)}>
                  Accept
                </button>
              )}
            </div>
            <pre className="mt-4 whitespace-pre-wrap rounded-xl bg-slate-50 p-4 text-sm text-slate-700">
              {doc.content}
            </pre>
          </article>
        ))}
      </div>
    </div>
  );
}
