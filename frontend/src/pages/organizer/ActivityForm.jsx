import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { ErrorBox, FieldError, Spinner, useLoad } from '../../components/ui.jsx';
import { toInputValue } from '../../format.js';

const EMPTY = { title: '', description: '', causeId: '', location: '', startAt: '', endAt: '', seats: 20, requirements: '', contact: '' };

/** Creare / editare activitate (Fig. A14): "Salveaza ciorna" sau "Publica activitatea". */
export default function ActivityForm() {
  const { id } = useParams();
  const editing = Boolean(id);
  const navigate = useNavigate();
  const causes = useLoad(() => api.get('/causes'));
  const [form, setForm] = useState(EMPTY);
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(editing);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  useEffect(() => {
    if (!editing) return;
    api.get(`/activities/${id}`).then((d) => {
      const s = d.summary;
      setStatus(s.status);
      setForm({
        title: s.title, description: d.description, causeId: s.cause.id, location: s.location,
        startAt: toInputValue(s.startAt), endAt: toInputValue(s.endAt), seats: s.seats,
        requirements: d.requirements || '', contact: d.contact || '',
      });
    }).catch(setError).finally(() => setLoading(false));
  }, [editing, id]);

  async function save(publish) {
    setBusy(true);
    setError(null);
    const body = { ...form, causeId: form.causeId ? Number(form.causeId) : null, seats: Number(form.seats), publish };
    try {
      const res = editing ? await api.put(`/activities/${id}`, body) : await api.post('/activities', body);
      navigate(`/activitati/${res.summary.id}`);
    } catch (e) {
      setError(e);
    } finally {
      setBusy(false);
    }
  }

  async function cancelActivity() {
    if (!window.confirm('Sigur anulezi activitatea? Voluntarii inscrisi nu vor mai putea participa.')) return;
    setBusy(true);
    try {
      await api.post(`/activities/${id}/cancel`);
      navigate('/org');
    } catch (e) {
      setError(e);
      setBusy(false);
    }
  }

  if (loading) return <Spinner />;
  return (
    <div style={{ maxWidth: 860 }}>
      <div className="page-head">
        <div>
          <div className="eyebrow">Activitati / {editing ? 'Editeaza' : 'Noua'}</div>
          <h1>{editing ? form.title : 'Activitate noua'}</h1>
          <p className="sub">{editing && status !== 'CIORNA' ? 'Modificarile vor fi vizibile imediat dupa salvare.' : 'Salveaz-o ca ciorna sau public-o direct.'}</p>
        </div>
      </div>
      <form className="card stack" onSubmit={(e) => { e.preventDefault(); save(true); }}>
        <ErrorBox error={error} />
        <label className="field">Titlul activitatii
          <input value={form.title} onChange={set('title')} required maxLength={200} />
          <FieldError error={error} name="title" />
        </label>
        <label className="field">Descriere
          <textarea value={form.description} onChange={set('description')} required />
          <FieldError error={error} name="description" />
        </label>
        <div className="grid grid-2">
          <label className="field">Cauza
            <select value={form.causeId} onChange={set('causeId')} required>
              <option value="">Alege cauza</option>
              {causes.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <FieldError error={error} name="causeId" />
          </label>
          <label className="field">Locatie
            <input value={form.location} onChange={set('location')} required />
            <FieldError error={error} name="location" />
          </label>
        </div>
        <div className="grid grid-3">
          <label className="field">Incepe la
            <input type="datetime-local" value={form.startAt} onChange={set('startAt')} required />
            <FieldError error={error} name="startAt" />
          </label>
          <label className="field">Se incheie la
            <input type="datetime-local" value={form.endAt} onChange={set('endAt')} required />
            <FieldError error={error} name="endAt" />
          </label>
          <label className="field">Numar de locuri
            <input type="number" min={1} max={1000} value={form.seats} onChange={set('seats')} required />
            <FieldError error={error} name="seats" />
          </label>
        </div>
        <FieldError error={error} name="intervalValid" />
        <div className="grid grid-2">
          <label className="field">Cerinte
            <input value={form.requirements} onChange={set('requirements')} placeholder="ex. incaltaminte comoda, apa" />
          </label>
          <label className="field">Contact
            <input value={form.contact} onChange={set('contact')} placeholder="ex. voluntariat@asmi.ro" />
          </label>
        </div>
        <div className="row between mt">
          {editing && status !== 'ANULATA' ? (
            <button type="button" className="btn link" style={{ color: 'var(--red)' }} onClick={cancelActivity} disabled={busy}>Anuleaza activitatea</button>
          ) : <span />}
          <div className="row">
            {(!editing || status === 'CIORNA') && (
              <button type="button" className="btn ghost" onClick={() => save(false)} disabled={busy}>Salveaza ciorna</button>
            )}
            <button className="btn green" disabled={busy}>{editing && status !== 'CIORNA' ? 'Salveaza modificarile' : 'Publica activitatea'}</button>
          </div>
        </div>
      </form>
    </div>
  );
}
