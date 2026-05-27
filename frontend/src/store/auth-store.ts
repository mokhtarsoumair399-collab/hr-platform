import { create } from "zustand";
import type { Role } from "../types/auth";

type AuthState = {
  accessToken: string | null;
  refreshToken: string | null;
  roles: Role[];
  setSession: (accessToken: string, refreshToken: string, roles: Role[]) => void;
  logout: () => void;
};

export const useAuthStore = create<AuthState>((set) => ({
  accessToken: null,
  refreshToken: null,
  roles: [],
  setSession: (accessToken, refreshToken, roles) => set({ accessToken, refreshToken, roles }),
  logout: () => set({ accessToken: null, refreshToken: null, roles: [] })
}));
