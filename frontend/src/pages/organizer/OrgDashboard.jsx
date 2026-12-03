import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import { ActivityStatus, CauseTag, ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';
import { fmtDateTime } from '../../format.js';

/** Panou principal organizator (Fig. A13): activitatile publicate ale organizatiei. */
export default function OrgDashboard() {
  const { user } = useAuth();
  const { data, error, loading } = useLoad(() => api.get('/organizer/activities'));
  const published = (data || []).filter((a) => a.status !== 'CIORNA' && a.status !== 'ANULATA').length;
  const participants = (data || []).reduce((s, a) => s + a.enrolledCount, 0);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Bun venit inapoi, {user.organization?.name}</div>
          <h1>Impactul vostru, pe scurt</h1>
        </div>
        <Link className="btn green" to="/org/activitati/noua">+ Activitate noua</Link>
      </div>

      <div className="stat-row" style={{ gridTemplateColumns: '1fr 1fr' }}>
        <div><div className="stat-label">Activitati publicate</div><div className="stat-value">{published}</div></div>
        <div><div className="stat-label">Inscrieri active</div><div className="stat-value">{participants}</div></div>
      </div>

      <h2 className="mt">Activitatile organizatiei</h2>
      <ErrorBox error={error} />
      {loading && !data ? <Spinner /> : (
        <div className="table-wrap mt-s">
          <table className="table">
            <thead>
              <tr><th>Activitate</th><th>Cauza</th><th>Cand</th><th>Inscrisi</th><th>Status</th><th /></tr>
            </thead>
            <tbody>
              {data.length === 0 && <tr><td colSpan={6} className="empty">Nu ai creat inca nicio activitate.</td></tr>}
              {data.map((a) => (
                <tr key={a.id}>
                  <td><Link to={`/activitati/${a.id}`}><strong>{a.title}</strong></Link></td>
                  <td><CauseTag cause={a.cause} /></td>
                  <td className="small">{fmtDateTime(a.startAt)}</td>
                  <td>{a.enrolledCount} / {a.seats}</td>
                  <td><ActivityStatus activity={a} /></td>
                  <td>
                    <div className="row" style={{ justifyContent: 'flex-end' }}>
                      {a.status !== 'ANULATA' && a.status !== 'FINALIZATA' && (
                        <Link className="btn ghost sm" to={`/org/activitati/${a.id}/editare`}>Editeaza</Link>
                      )}
                      {a.status === 'PUBLICATA' && <Link className="btn sm" to={`/org/activitati/${a.id}/live`}>Live</Link>}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
