import { useAuth } from '../../auth.jsx';
import { Avatar } from '../../components/ui.jsx';
import OrganizerRequestCard from './OrganizerRequestCard.jsx';

export default function Profile() {
  const { user, logout } = useAuth();
  return (
    <div style={{ maxWidth: 900 }}>
      <div className="hero" style={{ gridTemplateColumns: '1fr auto' }}>
        <div className="row">
          <Avatar name={user.name} />
          <div>
            <h2>{user.name}</h2>
            <p className="small" style={{ color: '#a3a39b' }}>{user.email} · Nivel {user.level}</p>
          </div>
        </div>
        <div><button className="btn ghost sm" onClick={logout}>Deconectare</button></div>
      </div>
      <div className="mt">
        <OrganizerRequestCard />
      </div>
    </div>
  );
}
