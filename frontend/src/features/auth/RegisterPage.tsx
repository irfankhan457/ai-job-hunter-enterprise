import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate } from "react-router-dom";
import { register as registerApi } from "./api";
import { useAuthStore } from "./authStore";
import { useState } from "react";
import { ApiError } from "@/shared/api/client";

const schema = z.object({
  organizationName: z.string().min(2).max(200),
  organizationSlug: z
    .string()
    .min(2)
    .max(64)
    .regex(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, "Lowercase letters, numbers, hyphens only"),
  fullName: z.string().min(2).max(200),
  email: z.string().email(),
  password: z.string().min(8).max(100),
});

type FormValues = z.infer<typeof schema>;

export function RegisterPage() {
  const navigate = useNavigate();
  const setSession = useAuthStore((s) => s.setSession);
  const [error, setError] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    setError(null);
    try {
      const result = await registerApi(values);
      setSession({
        accessToken: result.accessToken,
        refreshToken: result.refreshToken,
        user: result.user,
      });
      navigate("/app");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Registration failed");
    }
  }

  return (
    <div className="mx-auto flex min-h-screen max-w-lg flex-col justify-center px-6 py-10">
      <div className="card p-8">
        <h1 className="text-2xl font-bold">Create organization</h1>
        <p className="mt-1 text-sm text-slate-500">
          Spins up a tenant, owner account, and free plan subscription.
        </p>
        <form className="mt-6 grid gap-4" onSubmit={handleSubmit(onSubmit)}>
          <div>
            <label className="label">Organization name</label>
            <input className="input" {...register("organizationName")} />
          </div>
          <div>
            <label className="label">Slug</label>
            <input className="input" placeholder="acme-corp" {...register("organizationSlug")} />
          </div>
          <div>
            <label className="label">Your name</label>
            <input className="input" {...register("fullName")} />
          </div>
          <div>
            <label className="label">Work email</label>
            <input className="input" type="email" {...register("email")} />
          </div>
          <div>
            <label className="label">Password</label>
            <input className="input" type="password" {...register("password")} />
          </div>
          {error && <p className="text-sm text-red-600">{error}</p>}
          <button className="btn-primary w-full" disabled={isSubmitting}>
            {isSubmitting ? "Creating..." : "Create organization"}
          </button>
        </form>
        <p className="mt-4 text-sm text-slate-500">
          Already registered?{" "}
          <Link className="font-semibold text-brand-600" to="/login">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
