import { useNavigate, useLocation } from 'react-router-dom';
import useAuthStore from '../../store/authStore';
import styles from './Sidebar.module.css';

const NAV = [
  { label: 'Boards', path: '/dashboard', icon: '⊞' },
  { label: 'Browse', path: '/browse', icon: '⊕' },
  { label: 'Explore', path: '/explore', icon: '◎' },
];

export default function Sidebar() {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuthStore();
  console.log('user from store:', user);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <aside className={styles.sidebar}>
      <div className={styles.logo} onClick={() => navigate('/dashboard')}>
        Hue
      </div>

      <nav className={styles.nav}>
        {NAV.map((item) => (
          <button
            key={item.path}
            className={`${styles.navItem} ${location.pathname === item.path ? styles.active : ''}`}
            onClick={() => navigate(item.path)}
          >
            <span className={styles.icon}>{item.icon}</span>
            <span>{item.label}</span>
          </button>
        ))}
      </nav>

      <div className={styles.bottom}>
        <div className={styles.user}>
          <div className={styles.avatar}>
            {user?.username?.[0]?.toUpperCase()}
          </div>
          <span className={styles.username}>{user?.username}</span>
        </div>
        <button className={styles.logoutBtn} onClick={handleLogout}>
          Sign out
        </button>
      </div>
    </aside>
  );
}