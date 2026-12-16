import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { Avatar, ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime, fmtDuration, fmtTime } from '../../format.js';
import QrPanel from './QrPanel.jsx';

// ce scrie in dreptul fiecarui voluntar
function presence(row) {
  if (!row.attendanceId) return ['Nu a scanat', 'gray'];
  if (!row.checkOutTime) return ['Check-in ' + fmtTime(row.checkInTime), 'green'];
  if (row.status === 'DURATA_INSUFICIENTA') return ['Check-out, ' + fmtDuration(row.durationHours), 'amber'];
  return ['Check-out, ' + fmtDuration(row.durationHours), 'violet'];
}

// pagina organizatorului din timpul activitatii: codul QR + prezenta voluntarilor
export default function LiveActivity() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [activity, setActivity] = useState(null);
  const [rows, setRows] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api.get('/activities/' + id).then((data) => setActivity(data.summary)).catch(setError);

    function loadRows() {
      api.get('/activities/' + id + '/attendances').then(setRows).catch(setError);
    }
    loadRows();
    // lista se reincarca la 5 secunde ca sa apara scanarile noi
    const interval = setInterval(loadRows, 5000);
    return () => clearInterval(interval);
  }, [id]);

  async function finish() {
    if (!window.confirm('Inchei activitatea? Codul QR se opreste si nu se mai pot face scanari.')) return;
    setLoading(true);
    try {
      await api.post('/activities/' + id + '/finish');
      navigate('/org/activitati/' + id + '/prezente');
    } catch (err) {
      setError(err);
      setLoading(false);
    }
  }

  if (!activity) return error ? <ErrorBox error={error} /> : <Spinner />;
  const scanned = rows.filter((r) => r.attendanceId).length;

  return (
    <>
      <div className="page-head">
        <div>
          {activity.inProgress
            ? <div className="eyebrow" style={{ color: 'var(--red)' }}>In desfasurare</div>
            : <div className="eyebrow">Activitate</div>}
          <h1>{activity.title}</h1>
          <p className="sub">{fmtDateTime(activity.startAt)} - {fmtTime(activity.endAt)}, {activity.enrolledCount} voluntari inscrisi</p>
        </div>
        <div className="row">
          <Link className="btn ghost" to={'/activitati/' + id}>Detalii activitate</Link>
          <Link className="btn ghost" to={'/org/activitati/' + id + '/prezente'}>Prezente</Link>
        </div>
      </div>
      <ErrorBox error={error} />

      <div className="live">
        <QrPanel activityId={id} inProgress={activity.inProgress} />
        <div className="list">
          <div className="list-head row between">
            <div>
              <h3>Prezenta live</h3>
              <p className="tiny muted">{scanned} din {rows.length} inscrisi au scanat</p>
            </div>
            {activity.inProgress && <span className="status green">Live</span>}
          </div>
          <div>
            {rows.length === 0 && <p className="empty">Niciun voluntar inscris inca.</p>}
            {rows.map((r) => {
              const [label, color] = presence(r);
              return (
                <div key={r.enrollmentId} className="person">
                  <Avatar name={r.userName} />
                  <div style={{ flex: 1 }}>
                    <strong className="small">{r.userName}</strong>
                    <p className="tiny muted">{r.userEmail}</p>
                  </div>
                  <span className={'status ' + color}>{label}</span>
                </div>
              );
            })}
          </div>
          {activity.status === 'PUBLICATA' && (
            <div style={{ padding: 14 }}>
              <button className="btn block" disabled={loading} onClick={finish}>Incheie activitatea si confirma prezentele</button>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
