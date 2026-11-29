import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import useAuthStore from './store/authStore';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import NewBoardPage from './pages/NewBoardPage';
import BoardPage from './pages/BoardPage';
import AppLayout from './components/layout/AppLayout';
import BrowsePage from './pages/BrowsePage';
import ExplorePage from './pages/ExplorePage';

function ProtectedRoute({ children }) {
  const { isAuthenticated } = useAuthStore();
  return isAuthenticated ? children : <Navigate to="/login" />;
}

function ProtectedLayout({ children }) {
  const { isAuthenticated } = useAuthStore();
  return isAuthenticated ? (
    <AppLayout>{children}</AppLayout>
  ) : (
    <Navigate to="/login" />
  );
}

export default function App() {
  return (
    <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/" element={<Navigate to="/login" />} />
        <Route path="/dashboard" element={<ProtectedLayout><DashboardPage /></ProtectedLayout>} />
        <Route path="/board/new" element={<ProtectedLayout><NewBoardPage /></ProtectedLayout>} />
        <Route path="/board/:id" element={<ProtectedLayout><BoardPage /></ProtectedLayout>} />
        <Route path="/browse" element={<ProtectedLayout><BrowsePage /></ProtectedLayout>} />
        <Route path="/explore" element={<ProtectedLayout><ExplorePage /></ProtectedLayout>} />
      </Routes>
    </BrowserRouter>
  );
}