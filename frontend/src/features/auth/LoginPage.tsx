import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { useAuthStore } from "../../store/auth-store";
import type { Role } from "../../types/auth";

type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  roles: Role[];
};

export function LoginPage() {
  const navigate = useNavigate();
  const setSession = useAuthStore((state) => state.setSession);
  const [email, setEmail] = useState("admin@hr.local");
  const [password, setPassword] = useState("password123");
  const [error, setError] = useState<string | null>(null);

  async function login() {
    setError(null);
    try {
      const { data } = await api.post<AuthResponse>("/auth/login", { email, password });
      setSession(data.accessToken, data.refreshToken, data.roles);
      navigate("/");
    } catch {
      setError("Unable to sign in with those credentials.");
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-background px-4">
      <section className="w-full max-w-sm rounded-lg border border-border bg-card p-6 shadow-sm">
        <h1 className="text-2xl font-semibold">Sign in</h1>
        <div className="mt-6 grid gap-4">
          <label className="grid gap-2 text-sm">
            Email
            <input className="h-10 rounded-md border border-border bg-background px-3" value={email} onChange={(event) => setEmail(event.target.value)} />
          </label>
          <label className="grid gap-2 text-sm">
            Password
            <input className="h-10 rounded-md border border-border bg-background px-3" type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
          </label>
          {error && <p className="text-sm text-red-500">{error}</p>}
          <Button onClick={login}>Login</Button>
        </div>
      </section>
    </main>
  );
}
