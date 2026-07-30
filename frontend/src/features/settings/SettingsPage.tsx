import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { apiFetch } from "@/shared/api/client";
import { useAuthStore } from "@/features/auth/authStore";

type Member = { id: string; email: string; fullName: string; status: string; roles: string[] };
type Plan = { code: string; name: string; maxMembers: number; monthlyAiTokens: number; maxJobSources: number };
type Subscription = {
  planCode: string;
  planName: string;
  status: string;
  maxMembers: number;
  monthlyAiTokens: number;
  currentPeriodEnd: string;
};

export function SettingsPage() {
  const user = useAuthStore((s) => s.user);
  const queryClient = useQueryClient();
  const [memberForm, setMemberForm] = useState({
    email: "",
    fullName: "",
    temporaryPassword: "",
  });
  const [message, setMessage] = useState<string | null>(null);

  const members = useQuery({
    queryKey: ["members"],
    queryFn: () => apiFetch<Member[]>("/api/v1/org/members"),
  });
  const plans = useQuery({
    queryKey: ["plans"],
    queryFn: () => apiFetch<Plan[]>("/api/v1/billing/plans"),
  });
  const subscription = useQuery({
    queryKey: ["subscription"],
    queryFn: () => apiFetch<Subscription>("/api/v1/billing/subscription"),
  });

  const addMember = useMutation({
    mutationFn: () =>
      apiFetch("/api/v1/org/members", {
        method: "POST",
        body: JSON.stringify({
          ...memberForm,
          roles: ["CANDIDATE", "MEMBER"],
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["members"] });
      setMemberForm({ email: "", fullName: "", temporaryPassword: "" });
      setMessage("Member added");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  const changePlan = useMutation({
    mutationFn: (planCode: string) =>
      apiFetch("/api/v1/billing/subscription/change-plan", {
        method: "POST",
        body: JSON.stringify({ planCode }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["subscription"] });
      setMessage("Plan updated");
    },
    onError: (e: Error) => setMessage(e.message),
  });

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold">Settings</h1>
        <p className="mt-1 text-slate-500">
          {user?.organizationName} · plan {subscription.data?.planName || user?.planCode}
        </p>
      </header>

      <div className="grid gap-4 lg:grid-cols-2">
        <div className="card p-6">
          <h2 className="text-lg font-semibold">Subscription</h2>
          {subscription.data && (
            <div className="mt-3 space-y-1 text-sm text-slate-600">
              <p>
                {subscription.data.planName} ({subscription.data.status})
              </p>
              <p>Members limit: {subscription.data.maxMembers}</p>
              <p>AI tokens / month: {subscription.data.monthlyAiTokens.toLocaleString()}</p>
              <p>Period ends: {new Date(subscription.data.currentPeriodEnd).toLocaleDateString()}</p>
            </div>
          )}
          <div className="mt-4 flex flex-wrap gap-2">
            {(plans.data || []).map((plan) => (
              <button
                key={plan.code}
                className="btn-secondary"
                onClick={() => changePlan.mutate(plan.code)}
                disabled={changePlan.isPending}
              >
                {plan.name}
              </button>
            ))}
          </div>
        </div>

        <div className="card space-y-3 p-6">
          <h2 className="text-lg font-semibold">Add member</h2>
          <input
            className="input"
            placeholder="Full name"
            value={memberForm.fullName}
            onChange={(e) => setMemberForm({ ...memberForm, fullName: e.target.value })}
          />
          <input
            className="input"
            placeholder="Email"
            value={memberForm.email}
            onChange={(e) => setMemberForm({ ...memberForm, email: e.target.value })}
          />
          <input
            className="input"
            placeholder="Temporary password"
            type="password"
            value={memberForm.temporaryPassword}
            onChange={(e) => setMemberForm({ ...memberForm, temporaryPassword: e.target.value })}
          />
          <button className="btn-primary" onClick={() => addMember.mutate()} disabled={addMember.isPending}>
            Add member
          </button>
        </div>
      </div>

      {message && <p className="text-sm text-slate-600">{message}</p>}

      <div className="card p-6">
        <h2 className="text-lg font-semibold">Members</h2>
        <ul className="mt-4 divide-y divide-slate-100">
          {(members.data || []).map((m) => (
            <li key={m.id} className="flex flex-wrap items-center justify-between gap-2 py-3 text-sm">
              <div>
                <div className="font-medium">{m.fullName}</div>
                <div className="text-slate-500">{m.email}</div>
              </div>
              <div className="text-xs text-slate-500">{m.roles.join(", ")}</div>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}
