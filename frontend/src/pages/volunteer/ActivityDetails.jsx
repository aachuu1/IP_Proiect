import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import { ActivityStatus, CauseTag, ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';
import { fmtDateTime, fmtTime } from '../../format.js';

/** Pagina de detalii a activitatii, cu inscriere / anulare (Fig. A6). */
export default function ActivityDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const { data, setData, error, loading } = useLoad(() => api.get(`/activities/${id}`), [id]);
  const [actionError, setActionError] = useState(null);
  const [message, setMessage] = useState(null);
  const [busy, setBusy] = useState(false);

  async function act(fn, okMessage) {
    setBusy(true);
    setActionError(null);
    setMessage(null);
    try {
      setData(await fn());
      setMessage(okMessage);
    } catch (e) {
      setActionError(e);
    } finally {
      setBusy(false);
    }
  }

  if (loading && !data) return <Spinner />;
  if (error) return <ErrorBox error={error} />;
  const a = data.summary;
  const enrolled = data.myEnrollmentStatus === 'ACTIVA';
  const isVolunteer = user.role === 'VOLUNTAR';

  return (
    <div style={{ maxWidth: 860 }}>
      <Link to={isVolunteer ? '/activitati' : '/org'} className="btn link small">Inapoi</Link>
      <div className="card mt-s">
        <div className="row between">
          <CauseTag cause={a.cause} />
          <ActivityStatus activity={a} />
        </div>
        <p className="small mt" style={{ color: 'var(--green-dark)', fontWeight: 600 }}>Activitate organizata de {a.organizationName}</p>
        <h1 className="mt-s">{a.title}</h1>

        <div className="grid grid-2 mt">
          <div className="card" style={{ background: '#f6faf7' }}>
            <div className="stat-label">Cand</div>
            <strong>{fmtDateTime(a.startAt)} – {fmtTime(a.endAt)}</strong>
          </div>
          <div className="card" style={{ background: '#f6faf7' }}>
            <div className="stat-label">Unde</div>
            <strong>{a.location}</strong>
          </div>
        </div>

        <h3 className="mt">Despre activitate</h3>
        <p className="small mt-s" style={{ whiteSpace: 'pre-line' }}>{data.description}</p>
        {data.requirements && (<><h3 className="mt">Ce ai nevoie</h3><p className="small mt-s">{data.requirements}</p></>)}
        {data.contact && (<><h3 className="mt">Persoana de contact</h3><p className="small mt-s">{data.contact}</p></>)}

        <div className="card mt" style={{ background: 'var(--green-soft)', borderColor: '#cdeedb' }}>
          <strong style={{ color: 'var(--green-dark)' }}>{a.seatsLeft} locuri disponibile</strong>
          <p className="small muted">din {a.seats} de locuri · {a.enrolledCount} inscrisi</p>
        </div>

        <div className="mt stack">
          {message && <div className="alert success">{message}</div>}
          <ErrorBox error={actionError} />
          {isVolunteer && a.status === 'PUBLICATA' && (
            enrolled ? (
              <button className="btn danger block" disabled={busy}
                      onClick={() => act(() => api.del(`/activities/${id}/enroll`), 'Inscrierea a fost anulata. Locul a fost eliberat.')}>
                Anuleaza inscrierea
              </button>
            ) : (
              <button className="btn green block" disabled={busy || a.seatsLeft === 0}
                      onClick={() => act(() => api.post(`/activities/${id}/enroll`), 'Te-ai inscris! Activitatea apare in dashboard.')}>
                {a.seatsLeft === 0 ? 'Nu mai sunt locuri' : 'Inscrie-te la activitate'}
              </button>
            )
          )}
          {enrolled && <p className="small muted">Esti inscris. La activitate, scaneaza codul QR afisat de organizator la sosire si la plecare.</p>}
          {data.ownedByMe && (
            <div className="row">
              <Link className="btn ghost" to={`/org/activitati/${id}/editare`}>Editeaza</Link>
              <Link className="btn green" to={`/org/activitati/${id}/live`}>Activitate live</Link>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
