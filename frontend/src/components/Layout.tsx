import React from 'react';
import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Layout.css';

const Layout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="layout">
      <nav className="navbar">
        <div className="navbar-brand">
          <Link to="/">AIS Dark Vessel Tracker</Link>
        </div>
        <div className="navbar-menu">
          <Link to="/">Map</Link>
          <Link to="/vessels">Vessels</Link>
          <Link to="/alerts">Alerts</Link>
          {user?.role === 'admin' && <Link to="/users">Users</Link>}
        </div>
        <div className="navbar-user">
          <span>{user?.username} ({user?.role})</span>
          <button onClick={handleLogout}>Logout</button>
        </div>
      </nav>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;
