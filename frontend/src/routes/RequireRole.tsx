import { Navigate, Outlet } from "react-router-dom";
import { useAuthStore } from "../store/auth-store";
import type { Role } from "../types/auth";

export function RequireRole({ roles }: { roles: Role[] }) {
  const { accessToken, roles: userRoles } = useAuthStore();
  if (!accessToken) {
    return <Navigate to="/login" replace />;
  }
  if (!roles.some((role) => userRoles.includes(role))) {
    return <Navigate to="/" replace />;
  }
  return <Outlet />;
}
