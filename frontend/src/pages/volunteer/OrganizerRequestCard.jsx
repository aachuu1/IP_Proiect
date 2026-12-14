import { useState } from 'react';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import { ErrorBox, FieldError } from '../../components/ui.jsx';
import { fmtDateTime } from '../../format.js';

// eticheta, culoarea si explicatia pentru fiecare stare a cererii
const STATUS = {
  IN_ASTEPTARE: ['Cerere in asteptare', 'amber', 'Un administrator va verifica cererea.'],
  RESPINSA: ['Cerere respinsa', 'red', 'Poti corecta datele si retrimite cererea.'],
  REVOCATA: ['Rol revocat', 'red', 'Poti trimite o cerere noua.'],
  APROBATA: ['Aprobata', 'green', ''],
};

// cardul din profil cu cererea de cont de organizator
export default function OrganizerRequestCard() {
  const { user, refresh } = useAuth();
  const org = user.organization;
  const [showForm, setShowForm] = useState(false);
  const [name, setName] = useState(org ? org.name : '');
  const [description, setDescription] = useState(org ? org.description || '' : '');
  const [proof, setProof] = useState(org ? org.membershipProof : '');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  // se poate trimite o cerere daca nu exista una sau daca a fost respinsa/revocata
  const canSubmit = !org || org.status === 'RESPINSA' || org.status === 'REVOCATA';

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await api.post('/organizer-requests', { name, description, membershipProof: proof });
      await refresh();
      setShowForm(false);
    } catch (err) {
      setError(err);
    }
    setLoading(false);
  }

  return (
    <div className="card">
      <div className="row between">
        <h3>Cont de organizator</h3>
        {org && <span className={'status ' + STATUS[org.status][1]}>{STATUS[org.status][0]}</span>}
      </div>

      {org ? (
        <p className="small muted mt-s">{org.name} · trimisa {fmtDateTime(org.requestedAt)}. {STATUS[org.status][2]}</p>
      ) : (
        <p className="small muted mt-s">Faci parte dintr-o organizatie studenteasca? Solicita un cont de organizator pentru a publica activitati.</p>
      )}

      {canSubmit && !showForm && (
        <button className="btn ghost sm mt" onClick={() => setShowForm(true)}>
          {org ? 'Retrimite cererea' : 'Solicita cont de organizator'}
        </button>
      )}

      {showForm && (
        <form className="stack mt" onSubmit={handleSubmit}>
          <ErrorBox error={error} />
          <label className="field">Organizatia studenteasca <span className="req">*</span>
            <input value={name} onChange={(e) => setName(e.target.value)} required />
            <FieldError error={error} name="name" />
          </label>
          <label className="field">Descriere (optional)
            <input value={description} onChange={(e) => setDescription(e.target.value)} />
          </label>
          <label className="field">Dovada apartenentei <span className="req">*</span>
            <input value={proof} onChange={(e) => setProof(e.target.value)} required />
            <FieldError error={error} name="membershipProof" />
          </label>
          <div className="row">
            <button className="btn" disabled={loading}>Trimite cererea</button>
            <button type="button" className="btn ghost" onClick={() => setShowForm(false)}>Renunta</button>
          </div>
        </form>
      )}
    </div>
  );
}
