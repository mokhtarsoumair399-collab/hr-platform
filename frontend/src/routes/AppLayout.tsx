import { BarChart3, Bell, CalendarDays, Clock3, DollarSign, FileUp, LogOut, Shield, Users } from "lucide-react";
import { useQuery } from "@tanstack/react-query";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { Button } from "../components/ui/button";
import { api } from "../lib/api";
import { useAuthStore } from "../store/auth-store";

const nav = [
  { to: "/", label: "Dashboard", icon: BarChart3 },
  { to: "/employees", label: "Employees", icon: Users },
  { to: "/documents", label: "File Uploads", icon: FileUp },
  { to: "/leaves", label: "Leaves", icon: CalendarDays },
  { to: "/attendance", label: "Attendance", icon: Clock3 },
  { to: "/payroll", label: "Payroll", icon: DollarSign },
  { to: "/admin", label: "Admin", icon: Shield }
];

export function AppLayout() {
  const navigate = useNavigate();
  const { refreshToken, logout } = useAuthStore();
  const notifications = useQuery({
    queryKey: ["notifications"],
    queryFn: async () => (await api.get<Array<{ id: string; title: string; read: boolean }>>("/notifications")).data,
    retry: false
  });

  async function signOut() {
    if (refreshToken) {
      await api.post("/auth/logout", { refreshToken }).catch(() => undefined);
    }
    logout();
    navigate("/login");
  }

  return (
    <div className="grid min-h-screen bg-background text-foreground md:grid-cols-[240px_1fr]">
      <aside className="border-b border-border bg-card px-4 py-5 md:border-b-0 md:border-r">
        <div className="mb-8 flex items-center justify-between gap-3">
          <div className="text-xl font-semibold">HR Platform</div>
          <Button variant="ghost" className="h-9 w-9 px-0" onClick={signOut} title="Logout">
            <LogOut className="h-4 w-4" />
          </Button>
        </div>
        <nav className="grid gap-1">
          {nav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-md px-3 py-2 text-sm ${isActive ? "bg-muted font-medium" : "hover:bg-muted"}`
              }
            >
              <item.icon className="h-4 w-4" />
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <main className="min-w-0 p-5 md:p-8">
        <div className="mb-6 flex items-center justify-end gap-2 text-sm text-foreground/70">
          <Bell className="h-4 w-4" />
          {notifications.data?.filter((item) => !item.read).length ?? 0} unread
        </div>
        <Outlet />
      </main>
    </div>
  );
}
