import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import Icon from '../../components/Icon.jsx';
import { ActivityStatus, ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime, fmtTime } from '../../format.js';

export default function ActivityDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [actionError, setActionError] = useState(null);
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api.get('/activities/' + id).then(setData).catch(setError);
  }, [id]);

  async function enroll() {
    setLoading(true);
    setActionError(null);
    setMessage(null);
    try {
      setData(await api.post('/activities/' + id + '/enroll'));
      setMessage('Te-ai inscris! Activitatea apare in dashboard.');
    } catch (err) {
      setActionError(err);
    }
    setLoading(false);
  }

  async function cancelEnrollment() {
    setLoading(true);
    setActionError(null);
    setMessage(null);
    try {
      setData(await api.del('/activities/' + id + '/enroll'));
      setMessage('Inscrierea a fost anulata. Locul a fost eliberat.');
    } catch (err) {
      setActionError(err);
    }
    setLoading(false);
  }

  if (error) return <ErrorBox error={error} />;
  if (!data) return <Spinner />;

  const a = data.summary;
  const enrolled = data.myEnrollmentStatus === 'ACTIVA';
  const isVolunteer = user.role === 'VOLUNTAR';

  return (
    <div>
      <div className="details-back">
        <Link to={isVolunteer ? '/activitati' : '/org'} className="btn ghost sm"><Icon name="back" size={16} /> Inapoi</Link>
      </div>
      <div className="details mt-s">
        {/* banda de sus in culoarea cauzei */}
        <div className="banner" style={{ background: 'linear-gradient(135deg, ' + a.cause.color + '55, ' + a.cause.color + ')' }}>
          <span className="tag">{a.cause.name}</span>
        </div>
        <div className="body">
        <div className="row between">
          <p className="small" style={{ color: 'var(--green-dark)', fontWeight: 600 }}>Activitate organizata de {a.organizationName}</p>
          <ActivityStatus activity={a} />
        </div>
        <h1 className="mt-s" style={{ fontSize: 26 }}>{a.title}</h1>

        <div className="info-box mt">
          <div>
            <Icon name="calendar" size={22} />
            <div><strong>{fmtDateTime(a.startAt)}</strong><span>pana la {fmtTime(a.endAt)}</span></div>
          </div>
          <div>
            <Icon name="pin" size={22} />
            <div><strong>{a.location}</strong><span>locatia activitatii</span></div>
          </div>
        </div>

        <h3 className="mt">Despre activitate</h3>
        <p className="small mt-s" style={{ whiteSpace: 'pre-line' }}>{data.description}</p>
        {data.requirements && (
          <>
            <h3 className="mt">Ce ai nevoie</h3>
            <p className="small mt-s">{data.requirements}</p>
          </>
        )}
        {data.contact && (
          <>
            <h3 className="mt">Persoana de contact</h3>
            <p className="small mt-s">{data.contact}</p>
          </>
        )}

        <div className="seats-box mt">
          <strong style={{ color: 'var(--green-dark)' }}>{a.seatsLeft} locuri disponibile</strong>
          <p className="small muted">din {a.seats} de locuri · {a.enrolledCount} inscrisi</p>
        </div>

        <div className="mt stack">
          {message && <div className="alert success">{message}</div>}
          <ErrorBox error={actionError} />

          {isVolunteer && a.status === 'PUBLICATA' && enrolled && (
            <button className="btn danger block" disabled={loading} onClick={cancelEnrollment}>Anuleaza inscrierea</button>
          )}
          {isVolunteer && a.status === 'PUBLICATA' && !enrolled && (
            <button className="btn green block" disabled={loading || a.seatsLeft === 0} onClick={enroll}>
              {a.seatsLeft === 0 ? 'Nu mai sunt locuri' : 'Inscrie-te la activitate'}
            </button>
          )}
          {enrolled && (
            <p className="small muted">Esti inscris. La activitate, scaneaza codul QR afisat de organizator la sosire si la plecare.</p>
          )}

          {data.ownedByMe && (
            <div className="row">
              <Link className="btn ghost" to={'/org/activitati/' + id + '/editare'}>Editeaza</Link>
              <Link className="btn green" to={'/org/activitati/' + id + '/live'}>Activitate live</Link>
            </div>
          )}
        </div>
        </div>
      </div>
    </div>
  );
}
