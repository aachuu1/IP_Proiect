import { useAuth } from '../../auth.jsx';
import OrganizerRequestCard from './OrganizerRequestCard.jsx';

export default function Profile() {
  const { user, logout } = useAuth();

  return (
    <div style={{ maxWidth: 900 }}>
      <div className="hero">
        <div className="row">
          <div className="avatar-square">{user.name.split(' ').filter((p) => p).slice(0, 2).map((p) => p[0].toUpperCase()).join('')}</div>
          <div>
            <h2>{user.name}</h2>
            <p className="small" style={{ color: '#a3a39b' }}>{user.email} · Nivel {user.level}</p>
          </div>
        </div>
        <button className="btn outline-light sm" onClick={logout}>Deconectare</button>
      </div>
      <div className="mt">
        <OrganizerRequestCard />
      </div>
    </div>
  );
}
