import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Role } from "../../types/auth";

type UserAccount = {
  id: string;
  email: string;
  enabled: boolean;
  emailVerified: boolean;
  roles: Role[];
  createdAt: string;
};

type AuditLog = {
  id: string;
  actor: string;
  action: string;
  resource: string;
  occurredAt: string;
  metadata?: string;
};

const roleOptions: Role[] = ["ADMIN", "HR", "EMPLOYEE"];

function hasRole(user: UserAccount, role: Role) {
  return user.roles.includes(role);
}

function toggleRole(user: UserAccount, role: Role) {
  if (hasRole(user, role)) {
    const next = user.roles.filter((item) => item !== role);
    return next.length > 0 ? next : user.roles;
  }
  return [...user.roles, role];
}

export function AdminPage() {
  const queryClient = useQueryClient();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("password123");
  const [roles, setRoles] = useState<Role[]>(["EMPLOYEE"]);
  const [message, setMessage] = useState("");

  const users = useQuery({
    queryKey: ["admin", "users"],
    queryFn: async () => (await api.get<UserAccount[]>("/admin/users")).data
  });

  const auditLogs = useQuery({
    queryKey: ["admin", "audit-logs"],
    queryFn: async () => (await api.get<AuditLog[]>("/admin/audit-logs")).data
  });

  const createUser = useMutation({
    mutationFn: async () => api.post("/admin/users", {
      email,
      password,
      roles,
      enabled: true,
      emailVerified: true
    }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin"] });
      setEmail("");
      setPassword("password123");
      setRoles(["EMPLOYEE"]);
      setMessage("User created.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not create user."))
  });

  const updateUser = useMutation({
    mutationFn: async (user: UserAccount) => api.put(`/admin/users/${user.id}`, {
      roles: user.roles,
      enabled: user.enabled,
      emailVerified: user.emailVerified
    }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin"] });
      setMessage("User updated.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not update user."))
  });

  function updateLocalUser(user: UserAccount) {
    queryClient.setQueryData<UserAccount[]>(["admin", "users"], (current) =>
      current?.map((item) => item.id === user.id ? user : item) ?? current
    );
  }

  function toggleNewRole(role: Role) {
    setRoles((current) => {
      if (current.includes(role)) {
        const next = current.filter((item) => item !== role);
        return next.length > 0 ? next : current;
      }
      return [...current, role];
    });
  }

  return (
    <div className="grid gap-5">
      <header>
        <h1 className="text-2xl font-semibold">Admin Panel</h1>
        <p className="text-sm text-foreground/70">Manage user access and review system audit activity.</p>
      </header>

      <section className="grid gap-4 rounded-lg border border-border bg-card p-5 md:grid-cols-3">
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="User email" value={email} onChange={(event) => setEmail(event.target.value)} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Temporary password" value={password} onChange={(event) => setPassword(event.target.value)} />
        <div className="flex flex-wrap items-center gap-3">
          {roleOptions.map((role) => (
            <label className="flex items-center gap-2 text-sm" key={role}>
              <input type="checkbox" checked={roles.includes(role)} onChange={() => toggleNewRole(role)} />
              {role}
            </label>
          ))}
        </div>
        <Button className="md:col-span-3" disabled={!email || password.length < 8 || createUser.isPending} onClick={() => createUser.mutate()}>
          {createUser.isPending ? "Creating..." : "Create User"}
        </Button>
        {message && <p className="text-sm text-foreground/70 md:col-span-3">{message}</p>}
      </section>

      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">User</th>
              <th className="p-3">Roles</th>
              <th className="p-3">Flags</th>
              <th className="p-3">Created</th>
              <th className="p-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {(users.data ?? []).map((user) => (
              <tr className="border-t border-border" key={user.id}>
                <td className="p-3 font-medium">{user.email}</td>
                <td className="p-3">
                  <div className="flex flex-wrap gap-3">
                    {roleOptions.map((role) => (
                      <label className="flex items-center gap-2" key={role}>
                        <input type="checkbox" checked={hasRole(user, role)} onChange={() => updateLocalUser({ ...user, roles: toggleRole(user, role) })} />
                        {role}
                      </label>
                    ))}
                  </div>
                </td>
                <td className="p-3">
                  <div className="grid gap-2">
                    <label className="flex items-center gap-2">
                      <input type="checkbox" checked={user.enabled} onChange={(event) => updateLocalUser({ ...user, enabled: event.target.checked })} />
                      Enabled
                    </label>
                    <label className="flex items-center gap-2">
                      <input type="checkbox" checked={user.emailVerified} onChange={(event) => updateLocalUser({ ...user, emailVerified: event.target.checked })} />
                      Verified
                    </label>
                  </div>
                </td>
                <td className="p-3">{new Date(user.createdAt).toLocaleDateString()}</td>
                <td className="p-3">
                  <Button variant="secondary" disabled={updateUser.isPending} onClick={() => updateUser.mutate(user)}>
                    Save
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">When</th>
              <th className="p-3">Actor</th>
              <th className="p-3">Action</th>
              <th className="p-3">Resource</th>
              <th className="p-3">Metadata</th>
            </tr>
          </thead>
          <tbody>
            {(auditLogs.data ?? []).map((log) => (
              <tr className="border-t border-border" key={log.id}>
                <td className="p-3">{new Date(log.occurredAt).toLocaleString()}</td>
                <td className="p-3">{log.actor}</td>
                <td className="p-3">{log.action}</td>
                <td className="p-3">{log.resource}</td>
                <td className="p-3">{log.metadata ?? "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}
