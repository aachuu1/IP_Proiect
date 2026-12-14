import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import Icon from '../../components/Icon.jsx';
import { ActivityStatus, CauseTag, ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime } from '../../format.js';

const MONTHS = ['IAN', 'FEB', 'MAR', 'APR', 'MAI', 'IUN', 'IUL', 'AUG', 'SEP', 'OCT', 'NOI', 'DEC'];

export default function OrgDashboard() {
  const { user } = useAuth();
  const [activities, setActivities] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/organizer/activities').then(setActivities).catch(setError);
  }, []);

  // statistici simple pentru cardurile de sus
  let published = 0;
  let enrollments = 0;
  let drafts = 0;
  for (const a of activities || []) {
    if (a.status === 'PUBLICATA' || a.status === 'FINALIZATA') published++;
    if (a.status === 'CIORNA') drafts++;
    enrollments += a.enrolledCount;
  }

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow plain">Bun venit inapoi, {user.organization?.name}</div>
          <h1>Impactul vostru, pe scurt</h1>
        </div>
        <Link className="btn green" style={{ background: 'var(--mint)', color: '#062015' }} to="/org/activitati/noua">
          <Icon name="plus" size={16} /> Activitate noua
        </Link>
      </div>

      <div className="stat-cards">
        <div className="stat-card">
          <div className="top"><span className="stat-label">Activitati publicate</span><Icon name="calendar" /></div>
          <div className="stat-value">{published}</div>
        </div>
        <div className="stat-card">
          <div className="top"><span className="stat-label">Inscrieri active</span><Icon name="users" /></div>
          <div className="stat-value">{enrollments}</div>
        </div>
        <div className="stat-card">
          <div className="top"><span className="stat-label">Ciorne</span><Icon name="trend" /></div>
          <div className="stat-value">{drafts}</div>
        </div>
      </div>

      <ErrorBox error={error} />
      {!activities && !error && <Spinner />}
      {activities && (
        <div className="list mt">
          <div className="list-head"><h3>Activitati recente</h3></div>
          {activities.length === 0 && <div className="empty">Nu ai creat inca nicio activitate.</div>}
          {activities.map((a) => {
            const d = new Date(a.startAt);
            return (
              <div key={a.id} className="list-item">
                {/* patratel cu ziua si luna */}
                <div className="icon-square" style={{ width: 44, height: 44, flexDirection: 'column', gap: 0, lineHeight: 1.1 }}>
                  <strong style={{ color: 'var(--ink)', fontSize: 15 }}>{d.getDate()}</strong>
                  <span className="tiny">{MONTHS[d.getMonth()]}</span>
                </div>
                <div style={{ flex: 1, minWidth: 0 }}>
                  <Link to={'/activitati/' + a.id}><strong>{a.title}</strong></Link>
                  <div className="row small muted" style={{ gap: 8, marginTop: 4 }}>
                    <CauseTag cause={a.cause} />
                    <span>{fmtDateTime(a.startAt)}</span>
                    <span>· {a.enrolledCount} / {a.seats} inscrisi</span>
                  </div>
                </div>
                <ActivityStatus activity={a} />
                {(a.status === 'CIORNA' || a.status === 'PUBLICATA') && (
                  <Link className="btn ghost sm" to={'/org/activitati/' + a.id + '/editare'}>Editeaza</Link>
                )}
                {a.status === 'PUBLICATA' && (
                  <Link className="btn sm" to={'/org/activitati/' + a.id + '/live'}>Live</Link>
                )}
                {(a.status === 'PUBLICATA' || a.status === 'FINALIZATA') && (
                  <Link className="btn ghost sm" to={'/org/activitati/' + a.id + '/prezente'}>Prezente</Link>
                )}
                <Link to={'/activitati/' + a.id} className="muted"><Icon name="chevron" /></Link>
              </div>
            );
          })}
        </div>
      )}
    </>
  );
}
