import { useState } from 'react';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import { ErrorBox, FieldError } from '../../components/ui.jsx';
import { fmtDateTime } from '../../format.js';

const STATUS = {
  IN_ASTEPTARE: ['Cerere in asteptare', 'amber', 'Un administrator va verifica cererea.'],
  RESPINSA: ['Cerere respinsa', 'red', 'Poti corecta datele si retrimite cererea.'],
  REVOCATA: ['Rol revocat', 'red', 'Poti trimite o cerere noua daca faci din nou parte dintr-o organizatie.'],
  APROBATA: ['Aprobata', 'green', ''],
};

/** Starea cererii de organizator si formularul de solicitare / retrimitere (diagrama de stari 8.3). */
export default function OrganizerRequestCard() {
  const { user, refresh } = useAuth();
  const org = user.organization;
  const canSubmit = !org || org.status === 'RESPINSA' || org.status === 'REVOCATA';
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ name: org?.name || '', description: org?.description || '', membershipProof: org?.membershipProof || '' });
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await api.post('/organizer-requests', form);
      await refresh();
      setOpen(false);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  const [label, color, hint] = org ? STATUS[org.status] : [];
  return (
    <div className="card">
      <div className="row between">
        <h3>Cont de organizator</h3>
        {org && <span className={`status ${color}`}>{label}</span>}
      </div>
      {org ? (
        <p className="small muted mt-s">{org.name} · trimisa {fmtDateTime(org.requestedAt)}. {hint}</p>
      ) : (
        <p className="small muted mt-s">Faci parte dintr-o organizatie studenteasca? Solicita un cont de organizator pentru a publica activitati.</p>
      )}
      {canSubmit && !open && (
        <button className="btn ghost sm mt" onClick={() => setOpen(true)}>{org ? 'Retrimite cererea' : 'Solicita cont de organizator'}</button>
      )}
      {open && (
        <form className="stack mt" onSubmit={submit}>
          <ErrorBox error={error} />
          <label className="field">Organizatia studenteasca
            <input value={form.name} onChange={set('name')} required />
            <FieldError error={error} name="name" />
          </label>
          <label className="field">Descriere (optional)
            <input value={form.description || ''} onChange={set('description')} />
          </label>
          <label className="field">Dovada apartenentei
            <input value={form.membershipProof} onChange={set('membershipProof')} required />
            <FieldError error={error} name="membershipProof" />
          </label>
          <div className="row">
            <button className="btn" disabled={busy}>Trimite cererea</button>
            <button type="button" className="btn ghost" onClick={() => setOpen(false)}>Renunta</button>
          </div>
        </form>
      )}
    </div>
  );
}
