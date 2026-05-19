/**
 * AuthContext.jsx — Quản lý trạng thái đăng nhập toàn app
 * Thay thế: HttpSession trong Java Servlet
 */
import { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/axiosConfig';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser]       = useState(null);
  const [loading, setLoading] = useState(true);

  // Khi app khởi động — tự restore session từ localStorage
  useEffect(() => {
    const stored = localStorage.getItem('user');
    const token  = localStorage.getItem('token');
    if (stored && token) {
      setUser(JSON.parse(stored));
    }
    setLoading(false);
  }, []);

  const login = async (loginId, password) => {
    const res = await api.post('/auth/login', { email: loginId, username: loginId, password });
    const payload = res.data?.data ?? res.data;
    localStorage.setItem('token', payload.token);
    localStorage.setItem('user', JSON.stringify(payload.user));
    setUser(payload.user);
    return payload.user;
  };

  const register = async (payload) => {
    const res = await api.post('/auth/register', payload);
    const body = res.data?.data ?? res.data;
    localStorage.setItem('token', body.token);
    localStorage.setItem('user', JSON.stringify(body.user));
    setUser(body.user);
    return body.user;
  };

  const logout = async () => {
    try { await api.post('/auth/logout'); } catch {}
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  const isAdmin            = user?.role === 'Admin';
  const isStudent          = user?.role === 'Student';
  const isParent           = user?.role === 'Parent';
  const isMentor           = user?.role === 'Mentor';
  const isContentManager   = user?.role === 'Content Manager';
  const isContentApprover  = user?.role === 'Content Approver';

  return (
    <AuthContext.Provider value={{
      user, loading, login, register, logout,
      isAdmin, isStudent, isParent, isMentor, isContentManager, isContentApprover,
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};
