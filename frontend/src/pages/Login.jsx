import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { homeFor, useAuth } from '../auth.jsx';
import { ErrorBox } from '../components/ui.jsx';
import AuthHero from './AuthHero.jsx';

// conturile create de DemoDataSeeder, cate unul pentru fiecare scenariu
const DEMO_ACCOUNTS = [
  ['Voluntar', 'andreea@s.unibuc.ro'],
  ['Organizator', 'asmi@impactxp.ro'],
  ['Admin', 'admin@impactxp.ro'],
  ['ProfilXP', 'bertram1@s.unibuc.ro'],
  ['Voluntar nou', 'vlad@s.unibuc.ro'],
  ['Check-in facut', 'mihai@s.unibuc.ro'],
  ['Durata minima', 'daria@s.unibuc.ro'],
  ['Fara scanare', 'ioana@s.unibuc.ro'],
  ['Cerere in asteptare', 'elena@asmi.ro'],
  ['Cerere respinsa', 'bianca@s.unibuc.ro'],
];

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const user = await login(email, password);
      navigate(homeFor(user));
    } catch (err) {
      setError(err);
    }
    setLoading(false);
  }

  // completeaza formularul cu un cont de test
  function fillDemo(demoEmail) {
    setEmail(demoEmail);
    setPassword('Parola123!');
  }

  return (
    <div className="auth">
      <AuthHero />
      <div className="auth-form">
        <form onSubmit={handleSubmit}>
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
          <button className="btn block" disabled={loading}>{loading ? 'Se verifica...' : 'Intra in cont'}</button>
          <p className="small muted" style={{ textAlign: 'center' }}>
            Nu ai inca un cont? <Link to="/inregistrare" className="btn link">Inregistreaza-te</Link>
          </p>
          <div className="tiny muted" style={{ textAlign: 'center' }}>
            Conturi demo (parola <code>Parola123!</code>):{' '}
            {DEMO_ACCOUNTS.map(([label, demoEmail], i) => (
              <span key={demoEmail}>
                {i > 0 && ' · '}
                <button type="button" className="btn link tiny" onClick={() => fillDemo(demoEmail)}>{label}</button>
              </span>
            ))}
          </div>
        </form>
      </div>
    </div>
  );
}
