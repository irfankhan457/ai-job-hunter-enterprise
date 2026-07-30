import { Navigate, Route, Routes } from "react-router-dom";
import { useAuthStore } from "@/features/auth/authStore";
import { AppShell } from "@/app/AppShell";
import { LandingPage } from "@/features/auth/LandingPage";
import { LoginPage } from "@/features/auth/LoginPage";
import { RegisterPage } from "@/features/auth/RegisterPage";
import { DashboardPage } from "@/features/dashboard/DashboardPage";
import { ProfilePage } from "@/features/profile/ProfilePage";
import { JobsPage } from "@/features/jobs/JobsPage";
import { MatchesPage } from "@/features/matches/MatchesPage";
import { ApplicationsPage } from "@/features/applications/ApplicationsPage";
import { AiStudioPage } from "@/features/ai/AiStudioPage";
import { SettingsPage } from "@/features/settings/SettingsPage";

function Protected({ children }: { children: React.ReactNode }) {
  const token = useAuthStore((s) => s.accessToken);
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return <>{children}</>;
}

export function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/app"
        element={
          <Protected>
            <AppShell />
          </Protected>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="jobs" element={<JobsPage />} />
        <Route path="matches" element={<MatchesPage />} />
        <Route path="applications" element={<ApplicationsPage />} />
        <Route path="ai" element={<AiStudioPage />} />
        <Route path="settings" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
