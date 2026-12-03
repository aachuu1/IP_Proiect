import { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { Avatar, ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';
import { fmtDateTime, fmtTime } from '../../format.js';
import QrPanel from './QrPanel.jsx';

/** Gestionare activitate in desfasurare (Fig. A15): generare QR + lista inscrisilor. */
export default function LiveActivity() {
  const { id } = useParams();
  const activity = useLoad(() => api.get(`/activities/${id}`), [id]);
  const enrollments = useLoad(() => api.get(`/activities/${id}/enrollments`), [id]);

  useEffect(() => {
    const t = setInterval(enrollments.reload, 10000);
    return () => clearInterval(t);
  }, [enrollments.reload]);

  if (activity.loading && !activity.data) return <Spinner />;
  if (activity.error) return <ErrorBox error={activity.error} />;
  const a = activity.data.summary;

  return (
    <>
      <div className="page-head">
        <div>
          {a.inProgress ? <div className="eyebrow" style={{ color: 'var(--red)' }}>In desfasurare</div> : <div className="eyebrow">Activitate</div>}
          <h1>{a.title}</h1>
          <p className="sub">{fmtDateTime(a.startAt)} – {fmtTime(a.endAt)} · {a.enrolledCount} voluntari inscrisi</p>
        </div>
        <Link className="btn ghost" to={`/activitati/${id}`}>Detalii activitate</Link>
      </div>
      <div className="live">
        <QrPanel activityId={id} inProgress={a.inProgress} />
        <div className="card">
          <div className="row between">
            <div>
              <h3>Voluntari inscrisi</h3>
              <p className="tiny muted">{enrollments.data?.length ?? 0} din {a.seats} locuri</p>
            </div>
          </div>
          <ErrorBox error={enrollments.error} />
          <div className="mt-s">
            {enrollments.data?.length === 0 && <p className="empty">Niciun voluntar inscris inca.</p>}
            {enrollments.data?.map((e) => (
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
