import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import Icon from '../../components/Icon.jsx';
import { ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime, fmtHours } from '../../format.js';
import { ATTENDANCE_STATUS, TIER_LABEL, levelTitle } from '../../levels.js';
import OrganizerRequestCard from './OrganizerRequestCard.jsx';

// profilul voluntarului: istoric, gamification si progresul spre certificat
export default function Profile() {
  const { user, logout } = useAuth();
  const [profile, setProfile] = useState(null);
  const [error, setError] = useState(null);
  const [tab, setTab] = useState('istoric');

  useEffect(() => {
    api.get('/me/profile').then(setProfile).catch(setError);
  }, []);

  const initials = user.name.split(' ').filter((p) => p).slice(0, 2).map((p) => p[0].toUpperCase()).join('');

  return (
    <div style={{ maxWidth: 900 }}>
      <div className="hero">
        <div className="row">
          <div className="avatar-square">{initials}</div>
          <div>
            <h2>{user.name}</h2>
            <p className="small" style={{ color: '#a3a39b' }}>{user.email} - Nivel {profile ? profile.level : user.level}</p>
          </div>
        </div>
        <button className="btn outline-light sm" onClick={logout}>Deconectare</button>
      </div>

      <div className="tabs mt">
        <button className={tab === 'istoric' ? 'on' : ''} onClick={() => setTab('istoric')}>Istoric</button>
        <button className={tab === 'gamification' ? 'on' : ''} onClick={() => setTab('gamification')}>Gamification</button>
        <button className={tab === 'certificat' ? 'on' : ''} onClick={() => setTab('certificat')}>Certificat</button>
      </div>

      <ErrorBox error={error} />
      {!profile && !error && <Spinner />}
      {profile && tab === 'istoric' && <History profile={profile} />}
      {profile && tab === 'gamification' && <Gamification profile={profile} />}
      {profile && tab === 'certificat' && <Certificate profile={profile} />}

      <div className="mt">
        <OrganizerRequestCard />
      </div>
    </div>
  );
}

function History({ profile }) {
  if (profile.history.length === 0) {
    return <div className="card empty mt-s">Nu ai inca nicio prezenta inregistrata.</div>;
  }
  return (
    <div className="stack mt-s">
      {profile.history.map((h) => {
        const [label, color] = ATTENDANCE_STATUS[h.status];
        return (
          <Link key={h.attendanceId} to={'/activitati/' + h.activityId} className="notif" style={{ alignItems: 'center' }}>
            <div className="icon-square" style={{ color: 'var(--green)', background: 'var(--green-soft)' }}><Icon name="calendar" size={16} /></div>
            <div style={{ flex: 1 }}>
              <strong className="small">{h.activityTitle}</strong>
              <p className="tiny muted">{fmtDateTime(h.date)} - {h.organizationName}</p>
            </div>
            <div style={{ textAlign: 'right' }}>
              <strong className="small">{h.status === 'CONFIRMATA' ? fmtHours(h.confirmedHours) : '-'}</strong>
              <p className="tiny"><span className={'status ' + color}>{label}</span></p>
              {h.xpAwarded > 0 && <p className="tiny" style={{ color: 'var(--green-dark)', fontWeight: 700 }}>+{h.xpAwarded} XP</p>}
            </div>
          </Link>
        );
      })}
    </div>
  );
}

function Gamification({ profile }) {
  const percent = Math.min(100, Math.round(((profile.xpTotal - profile.currentLevelXp)
    / (profile.nextLevelXp - profile.currentLevelXp)) * 100));
  return (
    <div className="stack mt-s">
      <div className="card">
        <div className="row between">
          <div>
            <div className="stat-label">Nivel {profile.level} - {levelTitle(profile.level)}</div>
            <div className="stat-value">{profile.xpTotal} XP</div>
          </div>
          <div style={{ textAlign: 'right' }}>
            <div className="stat-label">Streak</div>
            <div className="stat-value" style={{ fontSize: 22 }}>{profile.streakWeeks} sapt. x{Number(profile.streakMultiplier)}</div>
          </div>
        </div>
        <div className="bar light"><span style={{ width: percent + '%' }} /></div>
        <p className="tiny muted">Inca {profile.nextLevelXp - profile.xpTotal} XP pana la nivelul {profile.level + 1}.</p>
      </div>

      <div className="card">
        <h3>Ore pe cauze</h3>
        <div className="stack mt-s">
          {profile.hoursByCause.map((c) => (
            <div key={c.cause.id} className="row between small">
              <span className="tag" style={{ background: c.cause.color + '1A', color: c.cause.color }}>{c.cause.name}</span>
              <strong>{fmtHours(c.hours)}</strong>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <h3>Insigne ({profile.badgesOwned})</h3>
        <div className="badge-grid mt-s">
          {profile.badges.map((b) => (
            <div key={b.id} className={b.owned ? 'badge owned' : 'badge'}>
              <Icon name="star" size={20} />
              <strong className="small">{b.name}</strong>
              <span className="tiny muted">{TIER_LABEL[b.tier]}, {b.tier === 'SPECIALA' ? '3 cauze' : Number(b.thresholdHours) + ' ore'}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function Certificate({ profile }) {
  const hours = Number(profile.confirmedHours);
  const threshold = Number(profile.certificateThresholdHours);
  const percent = Math.min(100, Math.round((hours / threshold) * 100));
  return (
    <div className="card mt-s">
      <h3>Certificat de voluntariat</h3>
      <p className="small muted mt-s">Certificatul se obtine dupa {threshold} de ore de voluntariat confirmate de organizatori.</p>
      <div className="bar light"><span style={{ width: percent + '%' }} /></div>
      <p className="small">
        <strong>{fmtHours(hours)}</strong> din {threshold} ore
        {hours < threshold ? ', mai ai ' + fmtHours(Math.round((threshold - hours) * 100) / 100) + ' pana la certificat.' : ', ai atins pragul pentru certificat.'}
      </p>
    </div>
  );
}
