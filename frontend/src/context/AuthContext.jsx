
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState
} from 'react';

import {
  AuthApi,
  loadAuth,
  saveAuth,
  setUnauthorizedHandler
} from '../api/client.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => loadAuth());

  const logout = useCallback(() => {
    saveAuth(null);
    setAuth(null);
  }, []);

  // Logout automatically if the server rejects the token.
  useEffect(() => {
    setUnauthorizedHandler(logout);
  }, [logout]);

  const store = useCallback((response) => {
    const next = {
      token: response.token,
      role: response.role,
      username: response.username,
      name: response.name
    };

    saveAuth(next);
    setAuth(next);

    return next;
  }, []);

  const value = useMemo(
    () => ({
      user: auth,
      isLoggedIn: !!auth,
      isAdmin: auth?.role === 'ADMIN',
      isPlayer: auth?.role === 'PLAYER',

      login: async (username, password) =>
        store(await AuthApi.login(username, password)),

      adminLogin: async (username, password) =>
        store(await AuthApi.adminLogin(username, password)),

      // Register player with profile photo and payment receipt.
      registerPlayer: async (data, photo, paymentReceipt) =>
        store(
          await AuthApi.register(data, photo, paymentReceipt)
        ),

      logout
    }),
    [auth, logout, store]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);

  if (!ctx) {
    throw new Error('useAuth must be used inside <AuthProvider>');
  }

  return ctx;
}
