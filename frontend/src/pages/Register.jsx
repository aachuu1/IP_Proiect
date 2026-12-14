import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { homeFor, useAuth } from '../auth.jsx';
import { ErrorBox, FieldError } from '../components/ui.jsx';
import AuthHero from './AuthHero.jsx';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [gdpr, setGdpr] = useState(false);
  const [wantsOrganizer, setWantsOrganizer] = useState(false);
  const [orgName, setOrgName] = useState('');
  const [orgDescription, setOrgDescription] = useState('');
  const [proof, setProof] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    setError(null);

    const data = {
      name,
      email,
      password,
      gdprConsent: gdpr,
      wantsOrganizer,
      organization: null,
    };
    if (wantsOrganizer) {
      data.organization = { name: orgName, description: orgDescription, membershipProof: proof };
    }

    try {
      const user = await register(data);
      // daca a cerut cont de organizator il ducem in profil unde vede starea cererii
      navigate(wantsOrganizer ? '/profil' : homeFor(user));
    } catch (err) {
      setError(err);
    }
    setLoading(false);
  }

  return (
    <div className="auth">
      <AuthHero />
      <div className="auth-form">
        <form onSubmit={handleSubmit}>
          <div>
            <div className="eyebrow">Incepe sa faci impact</div>
            <h1>Creeaza-ti contul</h1>
            <p className="sub">Alatura-te comunitatii IMPACT XP.</p>
          </div>
          <ErrorBox error={error} />
          <label className="field">Nume complet <span className="req">*</span>
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder="ex. Andrei Popescu" required />
            <FieldError error={error} name="name" />
          </label>
          <label className="field">Adresa de email <span className="req">*</span>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="nume@s.unibuc.ro" required />
            <FieldError error={error} name="email" />
          </label>
          <label className="field">Parola <span className="req">*</span>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimum 8 caractere" minLength={8} required />
            <FieldError error={error} name="password" />
          </label>

          <label className="check gdpr">
            <input type="checkbox" checked={gdpr} onChange={(e) => setGdpr(e.target.checked)} />
            <span>
              Sunt de acord cu prelucrarea datelor personale conform politicii GDPR. Colectam doar numele si email-ul,
              folosite pentru inscrieri, confirmarea orelor si recompense.
            </span>
          </label>
          <FieldError error={error} name="gdprConsent" />

          <label className="check">
            <input type="checkbox" checked={wantsOrganizer} onChange={(e) => setWantsOrganizer(e.target.checked)} />
            <span>Vreau cont de organizator (necesita aprobarea administratorului)</span>
          </label>

          {wantsOrganizer && (
            <div className="card stack">
              <label className="field">Organizatia studenteasca <span className="req">*</span>
                <input value={orgName} onChange={(e) => setOrgName(e.target.value)} placeholder="ex. ASMI" required />
                <FieldError error={error} name="organization.name" />
              </label>
              <label className="field">Descriere (optional)
                <input value={orgDescription} onChange={(e) => setOrgDescription(e.target.value)} placeholder="Facultatea, domeniul de activitate" />
              </label>
              <label className="field">Dovada apartenentei <span className="req">*</span>
                <input value={proof} onChange={(e) => setProof(e.target.value)} placeholder="ex. rol in organizatie, email institutional" required />
                <FieldError error={error} name="organization.membershipProof" />
              </label>
            </div>
          )}

          <button className="btn block" disabled={loading || !gdpr}>{loading ? 'Se creeaza...' : 'Creeaza cont'}</button>
          <p className="small muted" style={{ textAlign: 'center' }}>
            Ai deja cont? <Link to="/login" className="btn link">Intra in cont</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
