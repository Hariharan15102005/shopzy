import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { registerSessionCallbacks, setAccessToken } from '../services/apiClient';
import {
  loginUser,
  logoutAllDevices,
  logoutUser,
  refreshSession,
  registerUser,
} from '../services/authService';
import type { AuthResponse, LoginRequest, RegisterRequest, UserProfile } from '../types/auth';

interface AuthContextValue {
  user: UserProfile | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  isInitializing: boolean;
  login: (payload: LoginRequest) => Promise<UserProfile>;
  register: (payload: RegisterRequest) => Promise<UserProfile>;
  logout: () => Promise<void>;
  logoutAll: () => Promise<void>;
  refreshAuth: () => Promise<AuthResponse>;
  setUserProfile: (profile: UserProfile) => void;
  clearLocalSession: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

interface AuthProviderProps {
  children: ReactNode;
  skipBootstrap?: boolean;
}

export function AuthProvider({ children, skipBootstrap = false }: AuthProviderProps) {
  const queryClient = useQueryClient();
  const [user, setUser] = useState<UserProfile | null>(null);
  const [accessToken, setAccessTokenState] = useState<string | null>(null);
  const [isInitializing, setIsInitializing] = useState(!skipBootstrap);

  const applySession = useCallback((session: AuthResponse) => {
    setAccessToken(session.accessToken);
    setAccessTokenState(session.accessToken);
    setUser(session.user);
  }, []);

  const clearLocalSession = useCallback(() => {
    setAccessToken(null);
    setAccessTokenState(null);
    setUser(null);
    queryClient.removeQueries({ queryKey: ['account'] });
    queryClient.removeQueries({ queryKey: ['shop'] });
  }, [queryClient]);

  useEffect(() => {
    registerSessionCallbacks({
      onRefreshed: (session) => {
        setAccessTokenState(session.accessToken);
        setUser(session.user);
      },
      onExpired: () => {
        setAccessTokenState(null);
        setUser(null);
      },
    });
    return () => registerSessionCallbacks({});
  }, []);

  useEffect(() => {
    if (skipBootstrap) {
      setIsInitializing(false);
      return;
    }

    let cancelled = false;
    refreshSession()
      .then((session) => {
        if (!cancelled) {
          applySession(session);
        }
      })
      .catch(() => {
        if (!cancelled) {
          clearLocalSession();
        }
      })
      .finally(() => {
        if (!cancelled) {
          setIsInitializing(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [skipBootstrap, applySession, clearLocalSession]);

  const login = useCallback(
    async (payload: LoginRequest) => {
      const session = await loginUser(payload);
      applySession(session);
      return session.user;
    },
    [applySession]
  );

  const register = useCallback(
    async (payload: RegisterRequest) => {
      const session = await registerUser(payload);
      applySession(session);
      return session.user;
    },
    [applySession]
  );

  const logout = useCallback(async () => {
    try {
      await logoutUser();
    } finally {
      clearLocalSession();
    }
  }, [clearLocalSession]);

  const logoutAll = useCallback(async () => {
    try {
      await logoutAllDevices();
    } finally {
      clearLocalSession();
    }
  }, [clearLocalSession]);

  const refreshAuth = useCallback(async () => {
    const session = await refreshSession();
    applySession(session);
    return session;
  }, [applySession]);

  const setUserProfile = useCallback((profile: UserProfile) => {
    setUser(profile);
  }, []);

  const isAuthenticated = Boolean(user && accessToken);
  const isAdmin = Boolean(user?.roles?.includes('ROLE_ADMIN'));

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      accessToken,
      isAuthenticated,
      isAdmin,
      isInitializing,
      login,
      register,
      logout,
      logoutAll,
      refreshAuth,
      setUserProfile,
      clearLocalSession,
    }),
    [
      user,
      accessToken,
      isAuthenticated,
      isAdmin,
      isInitializing,
      login,
      register,
      logout,
      logoutAll,
      refreshAuth,
      setUserProfile,
      clearLocalSession,
    ]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
}
