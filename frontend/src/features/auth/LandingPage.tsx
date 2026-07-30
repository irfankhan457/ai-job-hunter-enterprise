import { Link } from "react-router-dom";

export function LandingPage() {
  return (
    <div className="mx-auto flex min-h-screen max-w-6xl flex-col justify-center px-6 py-16">
      <div className="grid items-center gap-12 lg:grid-cols-2">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-brand-600">
            Commercial SaaS
          </p>
          <h1 className="mt-3 text-4xl font-bold tracking-tight text-slate-900 sm:text-5xl">
            AI Job Hunter Enterprise
          </h1>
          <p className="mt-4 text-lg text-slate-600">
            Multi-tenant job discovery, deterministic matching, application tracking, and
            AI-assisted resume and cover letter generation — built for production SaaS.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link to="/register" className="btn-primary">
              Start free organization
            </Link>
            <Link to="/login" className="btn-secondary">
              Sign in
            </Link>
          </div>
        </div>
        <div className="card p-6">
          <ul className="space-y-4 text-sm text-slate-700">
            <li className="rounded-xl bg-slate-50 p-4">
              <strong>Tenant-isolated security</strong>
              <p className="mt-1 text-slate-500">JWT auth, RBAC, shared-schema multi-tenancy.</p>
            </li>
            <li className="rounded-xl bg-slate-50 p-4">
              <strong>Job ingestion pipeline</strong>
              <p className="mt-1 text-slate-500">Manual, CSV/JSON import, RSS and JSON feeds.</p>
            </li>
            <li className="rounded-xl bg-slate-50 p-4">
              <strong>AI document studio</strong>
              <p className="mt-1 text-slate-500">Provider-abstracted xAI gateway with usage metering.</p>
            </li>
          </ul>
        </div>
      </div>
    </div>
  );
}
