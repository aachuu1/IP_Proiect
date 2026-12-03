import { useState } from 'react';
import { api } from '../../api.js';
import { Avatar, ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';
import { fmtDateTime } from '../../format.js';

const FILTERS = [
  ['IN_ASTEPTARE', 'In asteptare'],
  ['APROBATA', 'Aprobate'],
  ['RESPINSA', 'Respinse'],
  ['', 'Toate'],
];
const STATUS = { IN_ASTEPTARE: ['In asteptare', 'amber'], APROBATA: ['Aprobata', 'green'], RESPINSA: ['Respinsa', 'red'], REVOCATA: ['Revocata', 'gray'] };

/** Aprobarea organizatorilor (Fig. A19). Aprobarea activeaza rolul de organizator. */
export default function AdminRequests() {
  const [filter, setFilter] = useState('IN_ASTEPTARE');
  const { data, error, loading, reload } = useLoad(
    () => api.get(`/admin/organizer-requests${filter ? `?status=${filter}` : ''}`), [filter]);
  const [selected, setSelected] = useState(null);
  const [actionError, setActionError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function act(org, action) {
    if (action === 'revoke' && !window.confirm(`Revoci rolul de organizator pentru ${org.name}?`)) return;
    setBusy(true);
    setActionError(null);
    try {
      await api.post(`/admin/organizer-requests/${org.id}/${action}`);
      setSelected(null);
      await reload();
    } catch (e) {
      setActionError(e);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Administrator</div>
          <h1>Cereri de organizator</h1>
          <p className="sub">Verifica dovada apartenentei la organizatia studenteasca si aproba organizatiile eligibile.</p>
        </div>
      </div>
      <div className="chips" style={{ marginBottom: 14 }}>
        {FILTERS.map(([value, label]) => (
          <button key={label} className={`chip ${filter === value ? 'on' : ''}`} onClick={() => setFilter(value)}>{label}</button>
        ))}
      </div>
      <ErrorBox error={error || actionError} />
      {loading && !data ? <Spinner /> : (
        <div className="table-wrap">
          <table className="table">
            <thead><tr><th>Organizatie</th><th>Solicitant</th><th>Data cererii</th><th>Status</th><th style={{ textAlign: 'right' }}>Actiune</th></tr></thead>
            <tbody>
              {data.length === 0 && <tr><td colSpan={5} className="empty">Nicio cerere.</td></tr>}
              {data.map((o) => (
                <tr key={o.id}>
                  <td><div className="row"><Avatar name={o.name} /><div><strong>{o.name}</strong><p className="tiny muted">{o.description}</p></div></div></td>
                  <td><strong className="small">{o.userName}</strong><p className="tiny muted">{o.userEmail}</p></td>
                  <td className="small">{fmtDateTime(o.requestedAt)}</td>
                  <td><span className={`status ${STATUS[o.status][1]}`}>{STATUS[o.status][0]}</span></td>
                  <td style={{ textAlign: 'right' }}>
                    {o.status === 'IN_ASTEPTARE' && <button className="btn sm" onClick={() => setSelected(o)}>Verifica</button>}
                    {o.status === 'APROBATA' && <button className="btn danger sm" disabled={busy} onClick={() => act(o, 'revoke')}>Revoca rol</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selected && (
        <div className="card mt" style={{ maxWidth: 640 }}>
          <h3>Verificare: {selected.name}</h3>
          <p className="small mt-s"><strong>Solicitant:</strong> {selected.userName} ({selected.userEmail})</p>
          {selected.description && <p className="small mt-s"><strong>Descriere:</strong> {selected.description}</p>}
          <p className="small mt-s"><strong>Dovada apartenentei:</strong> {selected.membershipProof}</p>
          <div className="row mt">
            <button className="btn green" disabled={busy} onClick={() => act(selected, 'approve')}>Aproba</button>
            <button className="btn danger" disabled={busy} onClick={() => act(selected, 'reject')}>Respinge</button>
            <button className="btn ghost" onClick={() => setSelected(null)}>Inchide</button>
          </div>
        </div>
      )}
    </>
  );
}
