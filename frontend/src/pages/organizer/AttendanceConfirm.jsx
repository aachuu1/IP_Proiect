import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../../api.js';
import { Avatar, ErrorBox, Spinner } from '../../components/ui.jsx';
import { fmtDateTime, fmtDuration, fmtHours, fmtTime, toInputValue } from '../../format.js';
import { ATTENDANCE_STATUS, REGISTRATION_LABEL } from '../../levels.js';

// pagina organizatorului: confirma, respinge, corecteaza sau adauga manual prezentele
export default function AttendanceConfirm() {
  const { id } = useParams();
  const [activity, setActivity] = useState(null);
  const [rows, setRows] = useState(null);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState(null);
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(false);

  function loadRows() {
    api.get('/activities/' + id + '/attendances').then(setRows).catch(setError);
  }

  useEffect(() => {
    api.get('/activities/' + id).then((data) => setActivity(data.summary)).catch(setError);
    loadRows();
  }, [id]);

  // ruleaza o actiune, afiseaza mesajul si reincarca lista
  async function run(action, successText) {
    setLoading(true);
    setError(null);
    setMessage(null);
    try {
      const res = await action();
      setMessage(typeof successText === 'function' ? successText(res) : successText);
      setEditing(null);
      loadRows();
    } catch (err) {
      setError(err);
    }
    setLoading(false);
  }

  // textul cu ce a primit voluntarul la confirmare
  function rewardText(res, name) {
    const g = res.gamification;
    let text = name + ': +' + g.xpAwarded + ' XP (' + g.baseXp + ' de baza';
    if (g.causeBonus > 0) text += ' + ' + g.causeBonus + ' bonus cauza noua';
    if (g.streakWeeks >= 2) text += ', x' + Number(g.streakMultiplier) + ' pentru ' + g.streakWeeks + ' saptamani la rand';
    text += ')';
    if (g.newLevel > g.previousLevel) text += ', a urcat la nivelul ' + g.newLevel;
    if (g.newBadges.length > 0) text += ', insigne noi: ' + g.newBadges.join(', ');
    return text + '.';
  }

  function confirm(row) {
    // organizatorul vede durata inregistrata si poate confirma alt numar de ore
    // la durata insuficienta propunem 1 ora, altfel durata calculata
    let suggested = '1';
    if (row.status !== 'DURATA_INSUFICIENTA' && row.durationHours) {
      suggested = String(Math.round(row.durationHours * 100) / 100);
    }
    const input = window.prompt('Durata inregistrata pentru ' + row.userName + ' este ' + fmtDuration(row.durationHours)
      + '. Cate ore confirmi? (ex. 2.5, iar 0.25 inseamna 15 minute)', suggested);
    if (input === null) return;
    const hours = Number(input.replace(',', '.'));
    run(() => api.post('/attendances/' + row.attendanceId + '/confirm', hours ? { hours } : {}),
      (res) => rewardText(res, row.userName));
  }

  function reject(row) {
    if (!window.confirm('Respingi prezenta lui ' + row.userName + '?')) return;
    run(() => api.post('/attendances/' + row.attendanceId + '/reject'), 'Prezenta lui ' + row.userName + ' a fost respinsa.');
  }

  function startEdit(row) {
    setEditing({
      row,
      checkIn: toInputValue(row.checkInTime || activity.startAt),
      checkOut: toInputValue(row.checkOutTime || activity.endAt),
    });
  }

  function saveEdit(e) {
    e.preventDefault();
    const row = editing.row;
    const body = { checkInTime: editing.checkIn + ':00', checkOutTime: editing.checkOut + ':00' };
    if (row.attendanceId) {
      run(() => api.put('/attendances/' + row.attendanceId, body), 'Orele pentru ' + row.userName + ' au fost corectate.');
    } else {
      run(() => api.post('/activities/' + id + '/attendances/manual', { ...body, enrollmentId: row.enrollmentId }),
        'Prezenta pentru ' + row.userName + ' a fost adaugata manual.');
    }
  }

  function confirmAll() {
    run(() => api.post('/activities/' + id + '/attendances/confirm-all'), (res) => {
      let text = res.confirmed + ' prezente confirmate.';
      if (res.skippedInsufficient > 0) text += ' ' + res.skippedInsufficient + ' cu durata insuficienta raman de verificat.';
      return text;
    });
  }

  if (!activity || !rows) return error ? <ErrorBox error={error} /> : <Spinner />;
  const toCheck = rows.filter((r) => r.status === 'DE_VERIFICAT').length;

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Confirmare prezente</div>
          <h1>{activity.title}</h1>
          <p className="sub">{fmtDateTime(activity.startAt)} - {fmtTime(activity.endAt)}, {rows.length} inscrisi, {toCheck} de verificat</p>
        </div>
        <div className="row">
          {activity.status === 'PUBLICATA' && <Link className="btn ghost" to={'/org/activitati/' + id + '/live'}>Inapoi la live</Link>}
          <button className="btn green" disabled={loading || toCheck === 0} onClick={confirmAll}>Confirma toate</button>
        </div>
      </div>

      {message && <div className="alert success" style={{ marginBottom: 12 }}>{message}</div>}
      <ErrorBox error={error} />

      {editing && (
        <form className="card mt-s" onSubmit={saveEdit} style={{ marginBottom: 14 }}>
          <h3>{editing.row.attendanceId ? 'Corecteaza orele' : 'Adauga prezenta manual'}: {editing.row.userName}</h3>
          <div className="grid grid-2 mt-s">
            <label className="field">Check-in <span className="req">*</span>
              <input type="datetime-local" value={editing.checkIn} required onChange={(e) => setEditing({ ...editing, checkIn: e.target.value })} />
            </label>
            <label className="field">Check-out <span className="req">*</span>
              <input type="datetime-local" value={editing.checkOut} required onChange={(e) => setEditing({ ...editing, checkOut: e.target.value })} />
            </label>
          </div>
          <div className="row mt-s">
            <button className="btn green sm" disabled={loading}>Salveaza</button>
            <button type="button" className="btn ghost sm" onClick={() => setEditing(null)}>Renunta</button>
          </div>
        </form>
      )}

      <div className="table-wrap mt-s">
        <table className="table">
          <thead>
            <tr><th>Voluntar</th><th>Check-in</th><th>Check-out</th><th>Durata</th><th>Tip</th><th>Status</th><th /></tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={7} className="empty">Niciun voluntar inscris.</td></tr>}
            {rows.map((r) => {
              const [label, color] = r.status ? ATTENDANCE_STATUS[r.status] : ['Fara prezenta', 'gray'];
              const open = r.status === 'DE_VERIFICAT' || r.status === 'DURATA_INSUFICIENTA' || r.status === 'IN_CURS';
              return (
                <tr key={r.enrollmentId}>
                  <td>
                    <div className="row" style={{ flexWrap: 'nowrap' }}>
                      <Avatar name={r.userName} />
                      <div><strong className="small">{r.userName}</strong><p className="tiny muted">{r.userEmail}</p></div>
                    </div>
                  </td>
                  <td className="small">{fmtTime(r.checkInTime)}</td>
                  <td className="small">{fmtTime(r.checkOutTime)}</td>
                  <td className="small">{fmtDuration(r.durationHours)}</td>
                  <td className="tiny">{REGISTRATION_LABEL[r.registrationType] || '-'}</td>
                  <td>
                    <span className={'status ' + color}>{label}</span>
                    {r.status === 'CONFIRMATA' && (
                      <p className="tiny" style={{ color: 'var(--green-dark)', fontWeight: 700 }}>{fmtHours(r.confirmedHours)}, +{r.xpAwarded} XP</p>
                    )}
                  </td>
                  <td>
                    <div className="row" style={{ justifyContent: 'flex-end' }}>
                      {!r.attendanceId && <button className="btn ghost sm" disabled={loading} onClick={() => startEdit(r)}>Adauga manual</button>}
                      {open && r.checkOutTime && <button className="btn green sm" disabled={loading} onClick={() => confirm(r)}>Confirma</button>}
                      {open && <button className="btn ghost sm" disabled={loading} onClick={() => startEdit(r)}>Editeaza</button>}
                      {open && <button className="btn danger sm" disabled={loading} onClick={() => reject(r)}>Respinge</button>}
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
      <p className="tiny muted mt-s">
        Prezentele sub 15 minute sunt marcate "Durata insuficienta" si nu se confirma automat: le poti confirma cu numarul de ore efectuate sau le poti respinge.
        Voluntarii care inca nu au facut check-out pot fi completati prin Editeaza.
      </p>
    </>
  );
}
