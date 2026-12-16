import { Html5Qrcode } from 'html5-qrcode';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import Icon from '../../components/Icon.jsx';
import { fmtDuration, fmtTime } from '../../format.js';

// prezenta voluntarului la activitatea in desfasurare; null daca mai are de inregistrat o sosire
async function loadAttendance() {
  const enrollments = await api.get('/me/enrollments');
  const inProgress = enrollments.filter((e) => e.activity.inProgress);
  const details = await Promise.all(inProgress.map((e) => api.get('/activities/' + e.activity.id)));
  const list = details.map((d) => d.myAttendance && {
    ...d.myAttendance, activityId: d.summary.id, activityTitle: d.summary.title,
  });
  const open = list.find((a) => a && !a.checkOutTime);
  if (open) return open;
  return list.includes(null) ? null : list[0] || null;
}

// mesajul de sub ore, dupa ce sosirea sau plecarea a fost inregistrata
function doneMessage(mode, attendance) {
  if (mode === 'checkin') {
    return attendance.checkOutTime
      ? 'Ai inregistrat si plecarea.'
      : 'La plecare, alege „Plecare” si scaneaza din nou codul.';
  }
  if (attendance.status === 'CONFIRMATA') return 'Organizatorul ti-a confirmat orele.';
  if (attendance.status === 'RESPINSA') return 'Organizatorul a respins prezenta.';
  if (attendance.status === 'DURATA_INSUFICIENTA') {
    return 'Ai stat mai putin de 15 minute, asa ca organizatorul va verifica prezenta.';
  }
  return 'Orele se adauga dupa confirmarea organizatorului.';
}

// pagina unde voluntarul scaneaza codul de pe ecranul organizatorului (sau scrie codul scurt)
export default function Scan() {
  const scannerRef = useRef(null);
  const busyRef = useRef(false);
  const [mode, setMode] = useState('checkin');
  const [cameraOn, setCameraOn] = useState(false);
  const [cameraError, setCameraError] = useState(null);
  const [shortCode, setShortCode] = useState('');
  const [attendance, setAttendance] = useState(null);
  const [error, setError] = useState(null);

  // modul ales e retinut si intr-un ref, ca sa il vada si functia apelata de camera
  const modeRef = useRef(mode);
  modeRef.current = mode;

  // pasul ales e deja facut, deci nu mai are ce scana
  const done = attendance && (mode === 'checkin' || attendance.checkOutTime);

  // la deschiderea paginii vedem daca voluntarul a sosit deja; atunci urmeaza plecarea
  useEffect(() => {
    loadAttendance()
      .then((a) => {
        setAttendance(a);
        if (a) setMode('checkout');
      })
      .catch(setError);
  }, []);

  function changeMode(newMode) {
    setMode(newMode);
    setError(null);
    stopCamera();
  }

  async function submit(payload) {
    // camera citeste codul de mai multe ori pe secunda, asa ca trimitem o singura data
    if (busyRef.current) return;
    busyRef.current = true;
    setError(null);
    try {
      const url = modeRef.current === 'checkin' ? '/attendance/checkin' : '/attendance/checkout';
      setAttendance(await api.post(url, payload));
      setShortCode('');
      await stopCamera();
    } catch (err) {
      setError(err);
    }
    setTimeout(() => { busyRef.current = false; }, 1500);
  }

  async function startCamera() {
    setCameraError(null);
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
        <button type="button" className={mode === 'checkin' ? 'chip on' : 'chip'} onClick={() => changeMode('checkin')}>
          Sosire (check-in){attendance && ' ✓'}
        </button>
        <button type="button" className={mode === 'checkout' ? 'chip on' : 'chip'} onClick={() => changeMode('checkout')}>
          Plecare (check-out){attendance?.checkOutTime && ' ✓'}
        </button>
      </div>

      {done && (
        <div className="card scan-done">
          <div className="scan-check"><Icon name="check" size={34} /></div>
          <h2>{mode === 'checkin' ? 'Sosire inregistrata' : 'Plecare inregistrata'}</h2>
          <p className="sub">{attendance.activityTitle}</p>
          <div className="scan-times">
            <div><span>Sosire</span><strong>{fmtTime(attendance.checkInTime)}</strong></div>
            {mode === 'checkout' && (
              <>
                <div><span>Plecare</span><strong>{fmtTime(attendance.checkOutTime)}</strong></div>
                <div><span>Durata</span><strong>{fmtDuration(attendance.durationHours)}</strong></div>
              </>
            )}
          </div>
          <p className="small muted" style={mode === 'checkout' && attendance.status === 'DURATA_INSUFICIENTA' ? { color: 'var(--amber)' } : null}>
            {doneMessage(mode, attendance)}
          </p>
          <Link className="btn ghost block mt" to={'/activitati/' + attendance.activityId}>Vezi activitatea</Link>
        </div>
      )}

      {/* cand pasul e facut doar ascundem scanarea, ca sa se poata opri camera corect */}
      <div style={{ display: done ? 'none' : 'block' }}>
        {attendance && (
          <p className="small muted" style={{ textAlign: 'center', marginBottom: 14 }}>
            Ai sosit la <strong>{fmtTime(attendance.checkInTime)}</strong> la {attendance.activityTitle}. Scaneaza sau introdu codul la plecare.
          </p>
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
    </div>
  );
}
