import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from './Icon.jsx';

// meniul din stanga, diferit pentru fiecare rol
const MENU = {
  VOLUNTAR: [
    { to: '/', label: 'Acasa', icon: 'home' },
    { to: '/activitati', label: 'Activitati', icon: 'calendar' },
    { to: '/scaneaza', label: 'Scaneaza', icon: 'scan' },
    { to: '/profil', label: 'Profil', icon: 'user' },
    { to: '/notificari', label: 'Notificari', icon: 'bell' },
  ],
  ORGANIZATOR: [
    { to: '/org', label: 'Panou principal', icon: 'grid' },
    { to: '/org/activitati/noua', label: 'Activitate noua', icon: 'plus' },
    { to: '/notificari', label: 'Notificari', icon: 'bell' },
  ],
  ADMIN: [
    { to: '/admin', label: 'Cereri organizatori', icon: 'users' },
    { to: '/notificari', label: 'Notificari', icon: 'bell' },
  ],
};

function initials(name) {
  return (name || '').split(' ').filter((p) => p).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
}

export default function Layout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [unread, setUnread] = useState(0);
  const [pending, setPending] = useState(0);

  // verificam notificarile necitite cand se schimba pagina
  useEffect(() => {
    api.get('/notifications')
      .then((data) => setUnread(data.unread))
      .catch(() => {});
    // adminul vede in meniu cate cereri asteapta
    if (user.role === 'ADMIN') {
      api.get('/admin/organizer-requests?status=IN_ASTEPTARE')
        .then((list) => setPending(list.length))
        .catch(() => {});
    }
  }, [location.pathname, user.role]);

  const isVolunteer = user.role === 'VOLUNTAR';
  const orgName = user.organization ? user.organization.name : '';

  let subtitle = 'Fapte bune, impact real';
  if (user.role === 'ADMIN') subtitle = 'Administrare platforma';
  if (user.role === 'ORGANIZATOR') subtitle = 'Operatiuni · ' + orgName;

  let roleText = 'Nivel ' + user.level + ' · ' + user.xpTotal + ' XP';
  if (user.role === 'ADMIN') roleText = 'Administrator';
  if (user.role === 'ORGANIZATOR') roleText = 'Organizator verificat';

  return (
    <div className="app">
      <aside className={isVolunteer ? 'sidebar' : 'sidebar org'}>
        <div className="brand">
          <div className={isVolunteer ? 'brand-mark' : 'brand-mark filled'}>IX</div>
          <div>
            IMPACT <span className="xp">XP</span>
            <small>{subtitle}</small>
          </div>
        </div>
        <div className="side-label">Meniu</div>
        <nav className="nav">
          {MENU[user.role].map((item) => (
            <NavLink key={item.to} to={item.to} end>
              <Icon name={item.icon} />
              <span>{item.label}</span>
              {item.to === '/notificari' && unread > 0 && <span className="dot" />}
              {item.to === '/admin' && pending > 0 && <span className="count">{pending}</span>}
            </NavLink>
          ))}
        </nav>
        <div className="side-footer">
          <div className="who">
            {!isVolunteer && <div className="avatar-green">{initials(user.name)}</div>}
            <div>
              <strong>{user.name}</strong>
              <small>{roleText}</small>
            </div>
          </div>
          <button type="button" onClick={logout}><Icon name="logout" size={16} /> Deconectare</button>
        </div>
      </aside>
      <div className="content">
        {/* organizatorul si adminul au o bara sus, ca in prototip */}
        {!isVolunteer && (
          <header className="topbar">
            <div>
              <div className="label">{user.role === 'ADMIN' ? 'Administrator' : 'Organizator · ' + orgName}</div>
              {user.role === 'ADMIN' && <div className="title">Cereri organizatori</div>}
            </div>
            <div className="row">
              <NavLink to="/notificari" className="icon-btn">
                <Icon name="bell" />
                {unread > 0 && <span className="dot" />}
              </NavLink>
              {user.role === 'ORGANIZATOR' && <span className="verified">Organizatie verificata</span>}
            </div>
          </header>
        )}
        <main className="main">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
