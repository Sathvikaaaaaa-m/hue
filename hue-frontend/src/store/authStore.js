import { create } from 'zustand';

const getUserFromStorage = () => {
  const username = localStorage.getItem('username');
  const email = localStorage.getItem('email');
  if (username && email) return { username, email };
  return null;
};

const useAuthStore = create((set) => ({
  user: getUserFromStorage(),
  token: localStorage.getItem('token') || null,
  isAuthenticated: !!localStorage.getItem('token'),

  login: (userData, token) => {
    localStorage.setItem('token', token);
    localStorage.setItem('username', userData.username);
    localStorage.setItem('email', userData.email);
    set({ user: userData, token, isAuthenticated: true });
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('email');
    set({ user: null, token: null, isAuthenticated: false });
  },

  setUser: (userData) => set({ user: userData }),
}));

export default useAuthStore;