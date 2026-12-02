import { createContext, useContext, useState } from 'react';
import { request } from './api';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(sessionStorage.getItem('user')); } catch { return null; }
  });

  async function login(loginStr, senha) {
    const token = btoa(unescape(encodeURIComponent(`${loginStr}:${senha}`)));
    const u = await request('/auth/me', { auth: token });
    sessionStorage.setItem('auth', token);
    sessionStorage.setItem('user', JSON.stringify(u));
    setUser(u);
    return u;
  }

  function logout() {
    sessionStorage.clear();
    setUser(null);
  }

  return <Ctx.Provider value={{ user, login, logout }}>{children}</Ctx.Provider>;
}