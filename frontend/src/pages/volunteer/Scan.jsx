import { Html5Qrcode } from 'html5-qrcode';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import Icon from '../../components/Icon.jsx';
import { fmtHours, fmtTime } from '../../format.js';

// pagina unde voluntarul scaneaza codul de pe ecranul organizatorului (sau scrie codul scurt)
export default function Scan() {
  const scannerRef = useRef(null);
  const busyRef = useRef(false);
  const [mode, setMode] = useState('checkin');
  const [cameraOn, setCameraOn] = useState(false);
  const [cameraError, setCameraError] = useState(null);
  const [shortCode, setShortCode] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  // modul ales e retinut si intr-un ref, ca sa il vada si functia apelata de camera
  const modeRef = useRef(mode);
  modeRef.current = mode;

  async function submit(payload) {
    // camera citeste codul de mai multe ori pe secunda, asa ca trimitem o singura data
    if (busyRef.current) return;
    busyRef.current = true;
    setError(null);
    try {
      const url = modeRef.current === 'checkin' ? '/attendance/checkin' : '/attendance/checkout';
      setResult(await api.post(url, payload));
      setShortCode('');
      await stopCamera();
    } catch (err) {
      setResult(null);
      setError(err);
    }
    setTimeout(() => { busyRef.current = false; }, 1500);
  }

  async function startCamera() {
    setCameraError(null);
    setResult(null);
    setError(null);
    // zona video trebuie sa fie vizibila inainte de pornire, altfel imaginea nu apare
    setCameraOn(true);
    await new Promise((resolve) => setTimeout(resolve, 50));
    try {
      const scanner = new Html5Qrcode('qr-reader');
      scannerRef.current = scanner;
      await scanner.start(
        { facingMode: 'environment' },
        { fps: 10, qrbox: { width: 220, height: 220 } },
        (text) => submit({ token: text.trim() }),
        () => {},
      );
    } catch (err) {
      scannerRef.current = null;
      setCameraOn(false);
      setCameraError('Camera nu a putut fi pornita. Verifica daca browserul are acces la camera sau foloseste codul scurt de mai jos.');
    }
  }

  async function stopCamera() {
    const scanner = scannerRef.current;
    scannerRef.current = null;
    if (scanner) {
      try {
        await scanner.stop();
        scanner.clear();
      } catch (err) {
        // camera era deja oprita
      }
    }
    setCameraOn(false);
  }

  // oprim camera cand se paraseste pagina
  useEffect(() => {
    return () => { stopCamera(); };
  }, []);

  return (
    <div className="scanner">
      <div className="page-head" style={{ justifyContent: 'center', textAlign: 'center' }}>
        <div>
          <div className="eyebrow">Prezenta verificata</div>
          <h1>Scaneaza codul QR</h1>
          <p className="sub">Alege daca ajungi sau pleci, apoi scaneaza codul de pe ecranul organizatorului.</p>
        </div>
      </div>

      <div className="chips" style={{ justifyContent: 'center', marginBottom: 16 }}>
        <button type="button" className={mode === 'checkin' ? 'chip on' : 'chip'} onClick={() => setMode('checkin')}>Sosire (check-in)</button>
        <button type="button" className={mode === 'checkout' ? 'chip on' : 'chip'} onClick={() => setMode('checkout')}>Plecare (check-out)</button>
      </div>

      {result && (
        <div className="seats-box stack" style={{ marginBottom: 14 }}>
          <div className="eyebrow">{result.action === 'CHECK_IN' ? 'Check-in confirmat' : 'Check-out inregistrat'}</div>
          <h2>{result.activityTitle}</h2>
          <p className="small">
            Sosire: <strong>{fmtTime(result.checkInTime)}</strong>
            {result.checkOutTime && (
              <> - Plecare: <strong>{fmtTime(result.checkOutTime)}</strong> - Durata: <strong>{fmtHours(result.durationHours)}</strong></>
            )}
          </p>
          <p className="small" style={result.status === 'DURATA_INSUFICIENTA' ? { color: 'var(--amber)' } : null}>{result.message}</p>
          <div className="row">
            <Link className="btn ghost sm" to={'/activitati/' + result.activityId}>Vezi activitatea</Link>
          </div>
        </div>
      )}

      {error && <div className="alert error" style={{ marginBottom: 14 }}>{error.message}</div>}

      <div className="scanner-box">
        <div id="qr-reader" style={{ width: '100%' }} />
        {!cameraOn && (
          <div className="stack" style={{ alignItems: 'center', padding: 28, textAlign: 'center' }}>
            <div className="qr-icon"><Icon name="scan" size={30} /></div>
            {cameraError
              ? <p className="small" style={{ color: '#fca5a5' }}>{cameraError}</p>
              : <p className="small">Porneste camera ca sa scanezi codul.</p>}
            <button className="btn green" style={{ background: 'var(--mint)', color: '#062015' }} onClick={startCamera}>Porneste camera</button>
          </div>
        )}
      </div>
      {cameraOn && (
        <div className="row between mt-s">
          <span className="tiny muted">Camera este pornita. Tine codul QR in patratul din mijloc.</span>
          <button className="btn ghost sm" onClick={stopCamera}>Opreste camera</button>
        </div>
      )}

      <form className="card mt" onSubmit={(e) => { e.preventDefault(); submit({ shortCode }); }}>
        <p className="small" style={{ textAlign: 'center', fontWeight: 600 }}>Nu poti scana? Introdu codul de 6 caractere</p>
        <div className="row mt-s" style={{ flexWrap: 'nowrap' }}>
          <input className="code-input" value={shortCode} maxLength={6} placeholder="ABC123"
                 onChange={(e) => setShortCode(e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, ''))} />
          <button className="btn green" disabled={shortCode.length !== 6}>Confirma</button>
        </div>
      </form>
    </div>
  );
}
