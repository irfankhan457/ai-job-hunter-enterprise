import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { apiFetch } from "@/shared/api/client";

type Skill = { id?: string; name: string; proficiency: string };
type Experience = {
  id?: string;
  title: string;
  company: string;
  location?: string | null;
  startDate?: string | null;
  endDate?: string | null;
  current: boolean;
  description?: string | null;
};
type Education = {
  id?: string;
  institution: string;
  degree?: string | null;
  fieldOfStudy?: string | null;
  startDate?: string | null;
  endDate?: string | null;
};
type Profile = {
  id: string;
  headline: string | null;
  summary: string | null;
  location: string | null;
  remotePreference: string;
  seniority: string;
  desiredSalaryMin: number | null;
  desiredSalaryMax: number | null;
  salaryCurrency: string | null;
  resumeText: string | null;
  skills: Skill[];
  experiences: Experience[];
  educations: Education[];
};

const emptyExperience = (): Experience => ({
  title: "",
  company: "",
  location: "",
  startDate: "",
  endDate: "",
  current: false,
  description: "",
});

const emptyEducation = (): Education => ({
  institution: "",
  degree: "",
  fieldOfStudy: "",
  startDate: "",
  endDate: "",
});

export function ProfilePage() {
  const queryClient = useQueryClient();
  const profileQuery = useQuery({
    queryKey: ["profile"],
    queryFn: () => apiFetch<Profile>("/api/v1/profiles/me"),
  });

  const [form, setForm] = useState({
    headline: "",
    summary: "",
    location: "",
    remotePreference: "ANY",
    seniority: "MID",
    desiredSalaryMin: "",
    desiredSalaryMax: "",
    resumeText: "",
    skillsCsv: "",
  });
  const [experiences, setExperiences] = useState<Experience[]>([]);
  const [educations, setEducations] = useState<Education[]>([]);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (profileQuery.data) {
      const p = profileQuery.data;
      setForm({
        headline: p.headline || "",
        summary: p.summary || "",
        location: p.location || "",
        remotePreference: p.remotePreference || "ANY",
        seniority: p.seniority || "MID",
        desiredSalaryMin: p.desiredSalaryMin?.toString() || "",
        desiredSalaryMax: p.desiredSalaryMax?.toString() || "",
        resumeText: p.resumeText || "",
        skillsCsv: (p.skills || []).map((s) => s.name).join(", "),
      });
      setExperiences(p.experiences?.length ? p.experiences : []);
      setEducations(p.educations?.length ? p.educations : []);
    }
  }, [profileQuery.data]);

  const save = useMutation({
    mutationFn: () =>
      apiFetch<Profile>("/api/v1/profiles/me", {
        method: "PUT",
        body: JSON.stringify({
          headline: form.headline,
          summary: form.summary,
          location: form.location,
          remotePreference: form.remotePreference,
          seniority: form.seniority,
          desiredSalaryMin: form.desiredSalaryMin ? Number(form.desiredSalaryMin) : null,
          desiredSalaryMax: form.desiredSalaryMax ? Number(form.desiredSalaryMax) : null,
          salaryCurrency: "USD",
          resumeText: form.resumeText,
          skills: form.skillsCsv
            .split(",")
            .map((s) => s.trim())
            .filter(Boolean)
            .map((name) => ({ name, proficiency: "ADVANCED" })),
          experiences: experiences
            .filter((e) => e.title.trim() && e.company.trim())
            .map((e) => ({
              id: e.id,
              title: e.title,
              company: e.company,
              location: e.location || null,
              startDate: e.startDate || null,
              endDate: e.current ? null : e.endDate || null,
              current: e.current,
              description: e.description || null,
            })),
          educations: educations
            .filter((e) => e.institution.trim())
            .map((e) => ({
              id: e.id,
              institution: e.institution,
              degree: e.degree || null,
              fieldOfStudy: e.fieldOfStudy || null,
              startDate: e.startDate || null,
              endDate: e.endDate || null,
            })),
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["profile"] });
      setMessage("Profile saved");
    },
    onError: (err: Error) => setMessage(err.message),
  });

  const extract = useMutation({
    mutationFn: () =>
      apiFetch<{ skills: string[] }>("/api/v1/profiles/me/extract-skills", {
        method: "POST",
        body: JSON.stringify({ text: form.resumeText || form.summary }),
      }),
    onSuccess: (data) => {
      setForm((f) => ({
        ...f,
        skillsCsv: Array.from(
          new Set([
            ...f.skillsCsv
              .split(",")
              .map((s) => s.trim())
              .filter(Boolean),
            ...data.skills,
          ])
        ).join(", "),
      }));
      setMessage("Skills extracted");
    },
    onError: (err: Error) => setMessage(err.message),
  });

  if (profileQuery.isLoading) {
    return <p>Loading profile...</p>;
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <header>
        <h1 className="text-3xl font-bold">Candidate profile</h1>
        <p className="mt-1 text-slate-500">Used by matching and AI document generation.</p>
      </header>

      <div className="card space-y-4 p-6">
        <div>
          <label className="label">Headline</label>
          <input className="input" value={form.headline} onChange={(e) => setForm({ ...form, headline: e.target.value })} />
        </div>
        <div>
          <label className="label">Summary</label>
          <textarea className="input min-h-28" value={form.summary} onChange={(e) => setForm({ ...form, summary: e.target.value })} />
        </div>
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Location</label>
            <input className="input" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          </div>
          <div>
            <label className="label">Remote preference</label>
            <select className="input" value={form.remotePreference} onChange={(e) => setForm({ ...form, remotePreference: e.target.value })}>
              {["ANY", "REMOTE", "HYBRID", "ONSITE"].map((v) => (
                <option key={v} value={v}>{v}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="label">Seniority</label>
            <select className="input" value={form.seniority} onChange={(e) => setForm({ ...form, seniority: e.target.value })}>
              {["INTERN", "JUNIOR", "MID", "SENIOR", "LEAD", "PRINCIPAL", "EXECUTIVE"].map((v) => (
                <option key={v} value={v}>{v}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="label">Skills (comma-separated)</label>
            <input className="input" value={form.skillsCsv} onChange={(e) => setForm({ ...form, skillsCsv: e.target.value })} />
          </div>
          <div>
            <label className="label">Desired salary min</label>
            <input className="input" value={form.desiredSalaryMin} onChange={(e) => setForm({ ...form, desiredSalaryMin: e.target.value })} />
          </div>
          <div>
            <label className="label">Desired salary max</label>
            <input className="input" value={form.desiredSalaryMax} onChange={(e) => setForm({ ...form, desiredSalaryMax: e.target.value })} />
          </div>
        </div>
        <div>
          <label className="label">Resume text</label>
          <textarea className="input min-h-40" value={form.resumeText} onChange={(e) => setForm({ ...form, resumeText: e.target.value })} />
        </div>
      </div>

      <div className="card space-y-4 p-6">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold">Work experience</h2>
          <button className="btn-secondary" type="button" onClick={() => setExperiences((list) => [...list, emptyExperience()])}>
            Add experience
          </button>
        </div>
        {experiences.map((exp, index) => (
          <div key={exp.id || index} className="space-y-3 rounded-xl border border-slate-200 p-4">
            <div className="grid gap-3 sm:grid-cols-2">
              <input className="input" placeholder="Title" value={exp.title} onChange={(e) => {
                const next = [...experiences];
                next[index] = { ...exp, title: e.target.value };
                setExperiences(next);
              }} />
              <input className="input" placeholder="Company" value={exp.company} onChange={(e) => {
                const next = [...experiences];
                next[index] = { ...exp, company: e.target.value };
                setExperiences(next);
              }} />
              <input className="input" placeholder="Location" value={exp.location || ""} onChange={(e) => {
                const next = [...experiences];
                next[index] = { ...exp, location: e.target.value };
                setExperiences(next);
              }} />
              <input className="input" type="date" value={exp.startDate || ""} onChange={(e) => {
                const next = [...experiences];
                next[index] = { ...exp, startDate: e.target.value };
                setExperiences(next);
              }} />
              <input className="input" type="date" disabled={exp.current} value={exp.endDate || ""} onChange={(e) => {
                const next = [...experiences];
                next[index] = { ...exp, endDate: e.target.value };
                setExperiences(next);
              }} />
              <label className="flex items-center gap-2 text-sm">
                <input type="checkbox" checked={exp.current} onChange={(e) => {
                  const next = [...experiences];
                  next[index] = { ...exp, current: e.target.checked, endDate: e.target.checked ? "" : exp.endDate };
                  setExperiences(next);
                }} />
                Current role
              </label>
            </div>
            <textarea className="input min-h-20" placeholder="Description" value={exp.description || ""} onChange={(e) => {
              const next = [...experiences];
              next[index] = { ...exp, description: e.target.value };
              setExperiences(next);
            }} />
            <button className="btn-secondary" type="button" onClick={() => setExperiences((list) => list.filter((_, i) => i !== index))}>
              Remove
            </button>
          </div>
        ))}
        {!experiences.length && <p className="text-sm text-slate-500">No experience entries yet.</p>}
      </div>

      <div className="card space-y-4 p-6">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold">Education</h2>
          <button className="btn-secondary" type="button" onClick={() => setEducations((list) => [...list, emptyEducation()])}>
            Add education
          </button>
        </div>
        {educations.map((edu, index) => (
          <div key={edu.id || index} className="space-y-3 rounded-xl border border-slate-200 p-4">
            <div className="grid gap-3 sm:grid-cols-2">
              <input className="input" placeholder="Institution" value={edu.institution} onChange={(e) => {
                const next = [...educations];
                next[index] = { ...edu, institution: e.target.value };
                setEducations(next);
              }} />
              <input className="input" placeholder="Degree" value={edu.degree || ""} onChange={(e) => {
                const next = [...educations];
                next[index] = { ...edu, degree: e.target.value };
                setEducations(next);
              }} />
              <input className="input" placeholder="Field of study" value={edu.fieldOfStudy || ""} onChange={(e) => {
                const next = [...educations];
                next[index] = { ...edu, fieldOfStudy: e.target.value };
                setEducations(next);
              }} />
              <input className="input" type="date" value={edu.startDate || ""} onChange={(e) => {
                const next = [...educations];
                next[index] = { ...edu, startDate: e.target.value };
                setEducations(next);
              }} />
              <input className="input" type="date" value={edu.endDate || ""} onChange={(e) => {
                const next = [...educations];
                next[index] = { ...edu, endDate: e.target.value };
                setEducations(next);
              }} />
            </div>
            <button className="btn-secondary" type="button" onClick={() => setEducations((list) => list.filter((_, i) => i !== index))}>
              Remove
            </button>
          </div>
        ))}
        {!educations.length && <p className="text-sm text-slate-500">No education entries yet.</p>}
      </div>

      {message && <p className="text-sm text-slate-600">{message}</p>}
      <div className="flex flex-wrap gap-3">
        <button className="btn-primary" onClick={() => save.mutate()} disabled={save.isPending}>
          {save.isPending ? "Saving..." : "Save profile"}
        </button>
        <button className="btn-secondary" onClick={() => extract.mutate()} disabled={extract.isPending}>
          Extract skills with AI
        </button>
      </div>
    </div>
  );
}
