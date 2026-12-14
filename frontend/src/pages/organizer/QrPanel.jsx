import { useEffect, useState } from 'react';
import { api } from '../../api.js';
import Icon from '../../components/Icon.jsx';

// afiseaza codul QR; il cerem din nou la 5 secunde, iar serverul il schimba inainte sa expire (60 s)
export default function QrPanel({ activityId, inProgress }) {
  const [qr, setQr] = useState(null);
  const [error, setError] = useState(null);
  const [secondsLeft, setSecondsLeft] = useState(0);

  function loadCurrent() {
    api.get('/activities/' + activityId + '/qr/current')
      .then((data) => {
        setQr(data);
        setError(null);
      })
      .catch((err) => {
        // 404 = codul nu a fost generat inca
        if (err.status === 404) setQr(null);
        else setError(err);
      });
  }

  // la deschiderea paginii vedem daca exista deja un cod activ
  useEffect(() => {
    loadCurrent();
  }, [activityId]);

  // cat timp codul e afisat il reimprospatam la 5 secunde
  useEffect(() => {
    if (!qr) return;
    const interval = setInterval(loadCurrent, 5000);
    return () => clearInterval(interval);
  }, [qr !== null, activityId]);

  // numaratoarea inversa de sub cod
  useEffect(() => {
    if (!qr) return;
    function update() {
      const ms = new Date(qr.expiresAt).getTime() - Date.now();
      setSecondsLeft(Math.max(0, Math.round(ms / 1000)));
    }
    update();
    const interval = setInterval(update, 1000);
    return () => clearInterval(interval);
  }, [qr]);

  async function generate() {
    setError(null);
    try {
      setQr(await api.post('/activities/' + activityId + '/qr/generate'));
    } catch (err) {
      setError(err);
    }
  }

  async function stop() {
    try {
      await api.post('/activities/' + activityId + '/qr/stop');
    } catch (err) {
      // nu conteaza, oricum ascundem codul
    }
    setQr(null);
  }

  return (
    <div className="qr-panel">
      {qr ? (
        <>
          <img src={qr.qrImage} alt="Cod QR pentru prezenta" />
          <div>
            <div className="tiny" style={{ color: '#9aa3b5', letterSpacing: '0.1em' }}>NU POTI SCANA? COD SCURT</div>
            <div className="short-code">{qr.shortCode}</div>
          </div>
          <div className="countdown">Se reimprospateaza automat · cod valabil inca {secondsLeft}s</div>
          <button className="btn outline-light sm" onClick={stop}>Opreste afisarea</button>
        </>
      ) : (
        <>
          <div className="qr-icon"><Icon name="qr" size={30} /></div>
          <h2>Pregatit pentru prezenta?</h2>
          <p className="small" style={{ color: '#9aa3b5', maxWidth: 380 }}>
            Afiseaza codul pe proiector. Acesta se va reimprospata automat la fiecare 60 de secunde.
          </p>
          <button className="btn green" style={{ background: 'var(--mint)', color: '#062015' }} onClick={generate} disabled={!inProgress}>Genereaza QR</button>
          {!inProgress && (
            <p className="tiny" style={{ color: '#fbbf24' }}>Codul se poate genera doar cand activitatea e in desfasurare.</p>
          )}
        </>
      )}
      {error && <div className="alert error">{error.message}</div>}
    </div>
  );
}
