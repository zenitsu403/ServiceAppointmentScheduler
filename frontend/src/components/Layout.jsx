import { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import ChatSidebar from './ChatSidebar';
import { canAccessPage } from '../utils/permissions';
import {
  LayoutDashboard,
  Users,
  Car,
  Calendar,
  LogOut
} from 'lucide-react';
import '../styles/Layout.css';

function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  // Load minimized state from localStorage
  const [isChatMinimized, setIsChatMinimized] = useState(() => {
    const saved = localStorage.getItem('chatMinimized');
    return saved === 'true';
  });

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const allNavItems = [
    { path: '/dashboard', icon: LayoutDashboard, label: 'Dashboard', page: 'dashboard' },
    { path: '/customers', icon: Users, label: 'Customers', page: 'customers' },
    { path: '/vehicles', icon: Car, label: 'Vehicles', page: 'vehicles' },
    { path: '/appointments', icon: Calendar, label: 'Appointments', page: 'appointments' },
  ];

  // Filter navigation items based on user permissions
  const navItems = allNavItems.filter(item => canAccessPage(user?.role, item.page));

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="sidebar-header">
          <h2>AI Scheduler</h2>
          <p className="user-role">{user?.role?.replace('_', ' ')}</p>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = location.pathname === item.path;
            return (
              <button
                key={item.path}
                onClick={() => navigate(item.path)}
                className={`nav-item ${isActive ? 'active' : ''}`}
              >
                <Icon size={20} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div className="user-info">
            <p className="user-name">{user?.firstName} {user?.lastName}</p>
            <p className="user-email">{user?.email}</p>
          </div>
          <button onClick={handleLogout} className="logout-btn">
            <LogOut size={20} />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      <main
        className="main-content"
        style={{
          right: isChatMinimized ? '60px' : '380px'
        }}
      >
        {children}
      </main>

      <ChatSidebar onMinimizeChange={setIsChatMinimized} />
    </div>
  );
}

export default Layout;

