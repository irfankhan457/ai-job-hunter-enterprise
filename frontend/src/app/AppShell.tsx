import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuthStore } from "@/features/auth/authStore";
import { logout } from "@/features/auth/api";
import clsx from "clsx";

const nav = [
  { to: "/app", label: "Dashboard", end: true },
  { to: "/app/profile", label: "Profile" },
  { to: "/app/jobs", label: "Jobs" },
  { to: "/app/matches", label: "Matches" },
  { to: "/app/applications", label: "Applications" },
  { to: "/app/ai", label: "AI Studio" },
  { to: "/app/settings", label: "Settings" },
];

export function AppShell() {
  const user = useAuthStore((s) => s.user);
  const refreshToken = useAuthStore((s) => s.refreshToken);
  const clearSession = useAuthStore((s) => s.clearSession);
  const navigate = useNavigate();

  async function onLogout() {
    try {
      await logout(refreshToken);
    } catch {
      // ignore network errors on logout
    }
    clearSession();
    navigate("/login");
  }

  return (
    <div className="min-h-screen lg:grid lg:grid-cols-[260px_1fr]">
      <aside className="border-b border-slate-200 bg-slate-950 text-white lg:border-b-0 lg:border-r lg:border-slate-800">
        <div className="px-6 py-6">
          <div className="text-xs font-semibold uppercase tracking-[0.2em] text-sky-300">
            AI Job Hunter
          </div>
          <div className="mt-1 text-lg font-semibold">Enterprise</div>
          <div className="mt-4 rounded-xl bg-white/5 px-3 py-2 text-sm text-slate-300">
            <div className="font-medium text-white">{user?.organizationName}</div>
            <div className="text-xs text-slate-400">{user?.email}</div>
          </div>
        </div>
        <nav className="flex gap-1 overflow-x-auto px-3 pb-4 lg:flex-col">
          {nav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                clsx(
                  "rounded-xl px-3 py-2 text-sm font-medium whitespace-nowrap transition",
                  isActive
                    ? "bg-brand-600 text-white"
                    : "text-slate-300 hover:bg-white/10 hover:text-white"
                )
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="hidden px-4 pb-6 lg:block">
          <button className="btn-secondary w-full border-slate-700 bg-transparent text-slate-200" onClick={onLogout}>
            Sign out
          </button>
        </div>
      </aside>
      <main className="px-4 py-6 sm:px-8">
        <Outlet />
      </main>
    </div>
  );
}
