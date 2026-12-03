import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { homeFor, useAuth } from '../auth.jsx';
import { ErrorBox } from '../components/ui.jsx';
import AuthHero from './AuthHero.jsx';

const DEMO = [
  ['Voluntar', 'andreea@s.unibuc.ro'],
  ['Organizator', 'asmi@impactxp.ro'],
  ['Admin', 'admin@impactxp.ro'],
];

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const user = await login(email, password);
      navigate(homeFor(user), { replace: true });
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
            <div className="eyebrow">Bine ai revenit</div>
            <h1>Intra in cont</h1>
            <p className="sub">Continua-ti parcursul de voluntar.</p>
          </div>
          <ErrorBox error={error} />
          <label className="field">Adresa de email
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="nume@s.unibuc.ro" required />
          </label>
          <label className="field">Parola
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimum 8 caractere" required />
          </label>
          <button className="btn block" disabled={busy}>{busy ? 'Se verifica…' : 'Intra in cont'}</button>
          <p className="small muted" style={{ textAlign: 'center' }}>
            Nu ai inca un cont? <Link to="/inregistrare" className="btn link">Inregistreaza-te</Link>
          </p>
          <div className="tiny muted" style={{ textAlign: 'center' }}>
            Conturi demo (parola <code>Parola123!</code>):{' '}
            {DEMO.map(([label, mail], i) => (
              <span key={mail}>
                {i > 0 && ' · '}
                <button type="button" className="btn link tiny" onClick={() => { setEmail(mail); setPassword('Parola123!'); }}>{label}</button>
              </span>
            ))}
          </div>
        </form>
      </div>
    </div>
  );
}
