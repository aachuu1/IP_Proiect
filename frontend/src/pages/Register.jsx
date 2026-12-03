import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { homeFor, useAuth } from '../auth.jsx';
import { ErrorBox, FieldError } from '../components/ui.jsx';
import AuthHero from './AuthHero.jsx';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: '', email: '', password: '', gdprConsent: false, wantsOrganizer: false,
    orgName: '', orgDescription: '', membershipProof: '',
  });
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const user = await register({
        name: form.name,
        email: form.email,
        password: form.password,
        gdprConsent: form.gdprConsent,
        wantsOrganizer: form.wantsOrganizer,
        organization: form.wantsOrganizer
          ? { name: form.orgName, description: form.orgDescription, membershipProof: form.membershipProof }
          : null,
      });
      navigate(form.wantsOrganizer ? '/profil' : homeFor(user), { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth">
      <AuthHero />
      <div className="auth-form">
        <form onSubmit={submit}>
          <div>
            <div className="eyebrow">Incepe sa faci impact</div>
            <h1>Creeaza-ti contul</h1>
            <p className="sub">Alatura-te comunitatii IMPACT XP.</p>
          </div>
          <ErrorBox error={error} />
          <label className="field">Nume complet
            <input value={form.name} onChange={set('name')} placeholder="ex. Andrei Popescu" required />
            <FieldError error={error} name="name" />
          </label>
          <label className="field">Adresa de email
            <input type="email" value={form.email} onChange={set('email')} placeholder="nume@s.unibuc.ro" required />
            <FieldError error={error} name="email" />
          </label>
          <label className="field">Parola
            <input type="password" value={form.password} onChange={set('password')} placeholder="Minimum 8 caractere" minLength={8} required />
            <FieldError error={error} name="password" />
          </label>
          <label className="check">
            <input type="checkbox" checked={form.gdprConsent} onChange={set('gdprConsent')} />
            <span>
              Sunt de acord cu prelucrarea datelor personale conform politicii GDPR. Colectam doar numele si email-ul,
              folosite pentru inscrieri, confirmarea orelor si recompense.
            </span>
          </label>
          <FieldError error={error} name="gdprConsent" />
          <label className="check">
            <input type="checkbox" checked={form.wantsOrganizer} onChange={set('wantsOrganizer')} />
            <span>Vreau cont de organizator (necesita aprobarea administratorului)</span>
          </label>
          {form.wantsOrganizer && (
            <div className="card stack">
              <label className="field">Organizatia studenteasca
                <input value={form.orgName} onChange={set('orgName')} placeholder="ex. ASMI" required />
                <FieldError error={error} name="organization.name" />
              </label>
              <label className="field">Descriere (optional)
                <input value={form.orgDescription} onChange={set('orgDescription')} placeholder="Facultatea, domeniul de activitate" />
              </label>
              <label className="field">Dovada apartenentei
                <input value={form.membershipProof} onChange={set('membershipProof')} placeholder="ex. rol in organizatie, email institutional" required />
                <FieldError error={error} name="organization.membershipProof" />
              </label>
              <FieldError error={error} name="organizationProvidedWhenRequested" />
            </div>
          )}
          <button className="btn block" disabled={busy || !form.gdprConsent}>{busy ? 'Se creeaza…' : 'Creeaza cont'}</button>
          <p className="small muted" style={{ textAlign: 'center' }}>
            Ai deja cont? <Link to="/login" className="btn link">Intra in cont</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
