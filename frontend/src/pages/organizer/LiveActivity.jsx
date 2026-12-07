import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { Avatar, ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime, fmtTime } from '../../format.js';
import QrPanel from './QrPanel.jsx';

// pagina organizatorului din timpul activitatii: codul QR + lista voluntarilor inscrisi
export default function LiveActivity() {
  const { id } = useParams();
  const [activity, setActivity] = useState(null);
  const [enrollments, setEnrollments] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/activities/' + id).then((data) => setActivity(data.summary)).catch(setError);

    function loadEnrollments() {
      api.get('/activities/' + id + '/enrollments').then(setEnrollments).catch(setError);
    }
    loadEnrollments();
    // lista se reincarca la 10 secunde ca sa apara inscrierile noi
    const interval = setInterval(loadEnrollments, 10000);
    return () => clearInterval(interval);
  }, [id]);

  if (error) return <ErrorBox error={error} />;
  if (!activity) return <Spinner />;

  return (
    <>
      <div className="page-head">
        <div>
          {activity.inProgress
            ? <div className="eyebrow" style={{ color: 'var(--red)' }}>In desfasurare</div>
            : <div className="eyebrow">Activitate</div>}
          <h1>{activity.title}</h1>
          <p className="sub">{fmtDateTime(activity.startAt)} - {fmtTime(activity.endAt)} · {activity.enrolledCount} voluntari inscrisi</p>
        </div>
        <Link className="btn ghost" to={'/activitati/' + id}>Detalii activitate</Link>
      </div>

      <div className="live">
        <QrPanel activityId={id} inProgress={activity.inProgress} />
        <div className="list">
          <div className="list-head row between">
            <div>
              <h3>Voluntari inscrisi</h3>
              <p className="tiny muted">{enrollments.length} din {activity.seats} locuri</p>
            </div>
            {activity.inProgress && <span className="status green">Live</span>}
          </div>
          <div>
            {enrollments.length === 0 && <p className="empty">Niciun voluntar inscris inca.</p>}
            {enrollments.map((e) => (
              <div key={e.enrollmentId} className="person">
                <Avatar name={e.userName} />
                <div style={{ flex: 1 }}>
                  <strong className="small">{e.userName}</strong>
                  <p className="tiny muted">{e.userEmail}</p>
                </div>
                <span className="status gray">Inscris</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </>
  );
}
