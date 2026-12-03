import { useCallback, useEffect, useRef, useState } from 'react';
import { api } from '../../api.js';

const POLL_MS = 5000;

/**
 * Afisarea codului QR (Raport proiectare 3.1.1): dupa "Genereaza QR", frontend-ul face polling
 * la 5 secunde; backend-ul emite automat un token nou inainte ca cel curent (TTL 60s) sa expire.
 * Sub QR se afiseaza codul scurt de 6 caractere (fallback 3.1.5).
 */
export default function QrPanel({ activityId, inProgress }) {
  const [qr, setQr] = useState(null);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const [now, setNow] = useState(Date.now());
  const timer = useRef(null);

  const poll = useCallback(async () => {
    try {
      setQr(await api.get(`/activities/${activityId}/qr/current`));
      setError(null);
    } catch (e) {
      if (e.code === 'QR_NOT_STARTED') setQr(null);
      else setError(e);
    }
  }, [activityId]);

  // La deschiderea paginii, reia afisarea daca exista deja un QR activ.
  useEffect(() => { poll(); }, [poll]);

  useEffect(() => {
    clearInterval(timer.current);
    if (qr) timer.current = setInterval(poll, POLL_MS);
    return () => clearInterval(timer.current);
  }, [qr?.token, poll]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    const t = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(t);
  }, []);

  async function generate() {
    setBusy(true);
    setError(null);
    try {
      setQr(await api.post(`/activities/${activityId}/qr/generate`));
    } catch (e) {
      setError(e);
    } finally {
      setBusy(false);
    }
  }

  async function stop() {
    await api.post(`/activities/${activityId}/qr/stop`).catch(() => {});
    setQr(null);
  }

  const secondsLeft = qr ? Math.max(0, Math.round((new Date(qr.expiresAt).getTime() - now) / 1000)) : 0;

  return (
    <div className="qr-panel">
      {qr ? (
        <>
          <img src={qr.qrImage} alt="Cod QR pentru prezenta" />
          <div>
            <div className="tiny" style={{ color: '#9aa3b5', letterSpacing: '0.1em' }}>NU POTI SCANA? COD SCURT</div>
            <div className="short-code">{qr.shortCode}</div>
          </div>
          <div className="countdown">Se reimprospateaza automat · token valabil inca {secondsLeft}s</div>
          <button className="btn ghost sm" onClick={stop}>Opreste afisarea</button>
        </>
      ) : (
        <>
          <div className="brand-mark" style={{ width: 64, height: 64, fontSize: 22 }}>QR</div>
          <h2>Pregatit pentru prezenta?</h2>
          <p className="small" style={{ color: '#9aa3b5', maxWidth: 380 }}>
            Afiseaza codul pe proiector. Acesta se va reimprospata automat la fiecare 60 de secunde.
          </p>
          <button className="btn green" onClick={generate} disabled={busy || !inProgress}>Genereaza QR</button>
          {!inProgress && <p className="tiny" style={{ color: '#fbbf24' }}>Codul se poate genera doar cand activitatea e in desfasurare.</p>}
        </>
      )}
      {error && <div className="alert error">{error.message}</div>}
    </div>
  );
}
