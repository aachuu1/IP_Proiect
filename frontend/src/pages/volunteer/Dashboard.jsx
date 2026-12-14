import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import ActivityCard from '../../components/ActivityCard.jsx';
import { ErrorBox, Spinner } from '../../components/ui.jsx';
import { levelTitle } from '../../levels.js';

const DAYS = ['Duminica', 'Luni', 'Marti', 'Miercuri', 'Joi', 'Vineri', 'Sambata'];
const MONTHS = ['ianuarie', 'februarie', 'martie', 'aprilie', 'mai', 'iunie', 'iulie', 'august', 'septembrie', 'octombrie', 'noiembrie', 'decembrie'];

export default function Dashboard() {
  const { user } = useAuth();
  const [enrollments, setEnrollments] = useState(null);
  const [profile, setProfile] = useState(null);
  const [error, setError] = useState(null);
  const today = new Date();

  useEffect(() => {
    api.get('/me/enrollments').then(setEnrollments).catch(setError);
    api.get('/me/profile').then(setProfile).catch(setError);
  }, []);

  // doar activitatile care nu s-au terminat inca
  const upcoming = (enrollments || []).filter((e) => new Date(e.activity.endAt) >= today);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">{DAYS[today.getDay()]}, {today.getDate()} {MONTHS[today.getMonth()]}</div>
          <h1>Buna, {user.name.split(' ')[0]}. Unde vrei sa ajuti in continuare?</h1>
        </div>
      </div>

      {profile && <XpSummary p={profile} />}

      <div className="row between mt">
        <div>
          <div className="eyebrow">In calendar</div>
          <h2>Urmeaza pentru tine</h2>
        </div>
        <Link to="/activitati" className="see-more">Descopera activitati</Link>
      </div>
      <ErrorBox error={error} />
      {!enrollments && !error && <Spinner />}
      {enrollments && (
        <div className="grid grid-2 mt">
          {upcoming.length === 0 && (
            <div className="card empty" style={{ gridColumn: '1 / -1' }}>Nu esti inscris la nicio activitate viitoare.</div>
          )}
          {upcoming.map((e) => <ActivityCard key={e.enrollmentId} activity={e.activity} />)}
        </div>
      )}
    </>
  );
}

// banda inchisa cu nivelul, XP-ul si streak-ul (ca in prototip)
function XpSummary({ p }) {
  const percent = Math.min(100, Math.round(((p.xpTotal - p.currentLevelXp) / (p.nextLevelXp - p.currentLevelXp)) * 100));
  return (
    <>
      <div className="xp-hero">
        <div>
          <div className="eyebrow" style={{ color: 'var(--mint)' }}>Nivel {p.level} - {levelTitle(p.level)}</div>
          <div className="row between" style={{ alignItems: 'flex-end' }}>
            <div className="big">{p.xpTotal} <span className="small" style={{ color: '#a3a39b' }}>XP</span></div>
            <span className="tiny" style={{ color: '#a3a39b' }}>{percent}%</span>
          </div>
          <div className="bar"><span style={{ width: percent + '%' }} /></div>
          <p className="tiny" style={{ color: '#a3a39b' }}>Inca {p.nextLevelXp - p.xpTotal} XP pana la nivelul {p.level + 1}.</p>
        </div>
        <div className="xp-side">
          <div className="eyebrow" style={{ color: '#a3a39b' }}>Saptamana aceasta</div>
          <div className="big" style={{ fontSize: 26 }}>x{Number(p.streakMultiplier)}</div>
          <p className="tiny" style={{ color: '#a3a39b' }}>
            {p.streakWeeks > 0 ? p.streakWeeks + ' saptamani de implicare constanta' : 'Participa saptamana asta ca sa incepi un streak'}
          </p>
        </div>
      </div>
      <div className="stat-row">
        <div><div className="stat-label">Ore confirmate</div><div className="stat-value">{String(Number(p.confirmedHours)).replace('.', ',')} h</div></div>
        <div><div className="stat-label">Activitati</div><div className="stat-value">{p.confirmedActivities}</div></div>
        <div className="row between" style={{ alignItems: 'flex-end' }}>
          <div><div className="stat-label">Insigne obtinute</div><div className="stat-value">{p.badgesOwned}</div></div>
          <Link to="/profil" className="btn link small">Vezi profilul</Link>
        </div>
      </div>
    </>
  );
}
