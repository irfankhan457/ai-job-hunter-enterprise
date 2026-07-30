import { apiFetch } from "@/shared/api/client";
import type { AuthUser } from "./authStore";

export type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
};

export function register(payload: {
  organizationName: string;
  organizationSlug: string;
  fullName: string;
  email: string;
  password: string;
}) {
  return apiFetch<AuthResponse>("/api/v1/auth/register", {
    method: "POST",
    body: JSON.stringify(payload),
  }, false);
}

export function login(payload: { email: string; password: string }) {
  return apiFetch<AuthResponse>("/api/v1/auth/login", {
    method: "POST",
    body: JSON.stringify(payload),
  }, false);
}

export function fetchMe() {
  return apiFetch<AuthUser>("/api/v1/me");
}

export function logout(refreshToken: string | null) {
  return apiFetch<void>(
    "/api/v1/auth/logout",
    {
      method: "POST",
      body: JSON.stringify({ refreshToken }),
    },
    false
  );
}
