import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';

const NAV = {
  VOLUNTAR: {
    label: 'Spatiul voluntarului',
    items: [
      { to: '/', label: 'Acasa', end: true },
      { to: '/activitati', label: 'Activitati' },
      { to: '/scaneaza', label: 'Scaneaza' },
      { to: '/profil', label: 'Profil' },
      { to: '/notificari', label: 'Notificari', badge: true },
    ],
  },
  ORGANIZATOR: {
    label: 'Operatiuni',
    items: [
      { to: '/org', label: 'Panou principal', end: true },
      { to: '/org/activitati/noua', label: 'Activitate noua' },
      { to: '/notificari', label: 'Notificari', badge: true },
    ],
  },
  ADMIN: {
    label: 'Meniu principal',
    items: [
      { to: '/admin', label: 'Cereri organizatori', end: true },
      { to: '/notificari', label: 'Notificari', badge: true },
    ],
  },
};

export default function Layout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [unread, setUnread] = useState(0);
  const nav = NAV[user.role];

  useEffect(() => {
    api.get('/notifications').then((n) => setUnread(n.unread)).catch(() => {});
  }, [location.pathname]);

  return (
    <div className="app">
      <aside className={`sidebar ${user.role !== 'VOLUNTAR' ? 'org' : ''}`}>
        <div className="brand">
          <div className="brand-mark">IX</div>
          <div>
            IMPACT <span className="xp">XP</span>
            <small>{user.role === 'ADMIN' ? 'Administrare platforma' : user.organization?.status === 'APROBATA' && user.role === 'ORGANIZATOR' ? `Operatiuni · ${user.organization.name}` : 'Fapte bune, impact real'}</small>
          </div>
        </div>
        <div className="side-label">{nav.label}</div>
        <nav className="nav">
          {nav.items.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end}>
              <span>{item.label}</span>
              {item.badge && unread > 0 && <span className="dot" />}
            </NavLink>
          ))}
        </nav>
        <div className="side-footer">
          <div>
            <strong>{user.name}</strong>
            <small>{user.role === 'VOLUNTAR' ? `Nivel ${user.level} · ${user.xpTotal} XP` : user.role === 'ADMIN' ? 'Administrator' : 'Organizator verificat'}</small>
          </div>
          <button type="button" onClick={logout}>Deconectare</button>
        </div>
      </aside>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
