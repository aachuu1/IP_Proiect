import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { ErrorBox, FieldError, Spinner } from '../../components/ui.jsx';
import { toInputValue } from '../../format.js';

const EMPTY_FORM = {
  title: '',
  description: '',
  causeId: '',
  location: '',
  startAt: '',
  endAt: '',
  seats: 20,
  requirements: '',
  contact: '',
};

// aceeasi pagina e folosita si pentru activitate noua si pentru editare
export default function ActivityForm() {
  const { id } = useParams();
  const isEdit = id !== undefined;
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY_FORM);
  const [status, setStatus] = useState(null);
  const [causes, setCauses] = useState([]);
  const [loadingPage, setLoadingPage] = useState(isEdit);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    api.get('/causes').then(setCauses).catch(setError);
  }, []);

  // la editare completam formularul cu datele activitatii
  useEffect(() => {
    if (!isEdit) return;
    api.get('/activities/' + id)
      .then((data) => {
        const a = data.summary;
        setStatus(a.status);
        setForm({
          title: a.title,
          description: data.description,
          causeId: a.cause.id,
          location: a.location,
          startAt: toInputValue(a.startAt),
          endAt: toInputValue(a.endAt),
          seats: a.seats,
          requirements: data.requirements || '',
          contact: data.contact || '',
        });
      })
      .catch(setError)
      .finally(() => setLoadingPage(false));
  }, [id, isEdit]);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function save(publish) {
    setSaving(true);
    setError(null);
    const body = {
      ...form,
      causeId: form.causeId ? Number(form.causeId) : null,
      seats: Number(form.seats),
      publish: publish,
    };
    try {
      let result;
      if (isEdit) {
        result = await api.put('/activities/' + id, body);
      } else {
        result = await api.post('/activities', body);
      }
      navigate('/activitati/' + result.summary.id);
    } catch (err) {
      setError(err);
      setSaving(false);
    }
  }

  async function cancelActivity() {
    if (!window.confirm('Sigur anulezi activitatea? Voluntarii inscrisi nu vor mai putea participa.')) return;
    try {
      await api.post('/activities/' + id + '/cancel');
      navigate('/org');
    } catch (err) {
      setError(err);
    }
  }

  if (loadingPage) return <Spinner />;

  const isDraft = !isEdit || status === 'CIORNA';

  return (
    <div style={{ maxWidth: 860 }}>
      <div className="page-head">
        <div>
          <div className="eyebrow">Activitati / {isEdit ? 'Editeaza' : 'Noua'}</div>
          <h1>{isEdit ? form.title : 'Activitate noua'}</h1>
          <p className="sub">{isDraft ? 'Salveaz-o ca ciorna sau public-o direct.' : 'Modificarile vor fi vizibile imediat dupa salvare.'}</p>
        </div>
      </div>

      <form className="card stack" onSubmit={(e) => { e.preventDefault(); save(true); }}>
        <ErrorBox error={error} />
        <p className="tiny muted">Campurile marcate cu <span className="req">*</span> sunt obligatorii.</p>
        <label className="field">Titlul activitatii <span className="req">*</span>
          <input name="title" value={form.title} onChange={handleChange} required />
          <FieldError error={error} name="title" />
        </label>
        <label className="field">Descriere <span className="req">*</span>
          <textarea name="description" value={form.description} onChange={handleChange} required />
          <FieldError error={error} name="description" />
        </label>
        <div className="grid grid-2">
          <label className="field">Cauza <span className="req">*</span>
            <select name="causeId" value={form.causeId} onChange={handleChange} required>
              <option value="">Alege cauza</option>
              {causes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <FieldError error={error} name="causeId" />
          </label>
          <label className="field">Locatie <span className="req">*</span>
            <input name="location" value={form.location} onChange={handleChange} required />
            <FieldError error={error} name="location" />
          </label>
        </div>
        <div className="grid grid-3">
          <label className="field">Incepe la <span className="req">*</span>
            <input type="datetime-local" name="startAt" value={form.startAt} onChange={handleChange} required />
            <FieldError error={error} name="startAt" />
          </label>
          <label className="field">Se incheie la <span className="req">*</span>
            <input type="datetime-local" name="endAt" value={form.endAt} onChange={handleChange} required />
            <FieldError error={error} name="endAt" />
          </label>
          <label className="field">Numar de locuri <span className="req">*</span>
            <input type="number" min={1} name="seats" value={form.seats} onChange={handleChange} required />
            <FieldError error={error} name="seats" />
          </label>
        </div>
        <div className="grid grid-2">
          <label className="field">Cerinte
            <input name="requirements" value={form.requirements} onChange={handleChange} placeholder="ex. incaltaminte comoda, apa" />
          </label>
          <label className="field">Contact
            <input name="contact" value={form.contact} onChange={handleChange} placeholder="ex. voluntariat@asmi.ro" />
          </label>
        </div>

        <div className="row between mt">
          {isEdit && status !== 'ANULATA' ? (
            <button type="button" className="btn link" style={{ color: 'var(--red)' }} onClick={cancelActivity} disabled={saving}>
              Anuleaza activitatea
            </button>
          ) : <span />}
          <div className="row">
            {isDraft && (
              <button type="button" className="btn ghost" onClick={() => save(false)} disabled={saving}>Salveaza ciorna</button>
            )}
            <button className="btn green" disabled={saving}>{isDraft ? 'Publica activitatea' : 'Salveaza modificarile'}</button>
          </div>
        </div>
      </form>
    </div>
  );
}
