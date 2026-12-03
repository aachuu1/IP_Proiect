import { useCallback, useEffect, useState } from 'react';

export function ErrorBox({ error }) {
  if (!error) return null;
  return <div className="alert error">{error.message || String(error)}</div>;
}

export function FieldError({ error, name }) {
  const msg = error?.fields?.[name];
  return msg ? <span className="field-error">{msg}</span> : null;
}

export function Spinner({ label = 'Se incarca…' }) {
  return <div className="spinner">{label}</div>;
}

export function CauseTag({ cause }) {
  if (!cause) return null;
  return (
    <span className="tag" style={{ background: `${cause.color}1A`, color: cause.color }}>
      {cause.name}
    </span>
  );
}

export function Avatar({ name }) {
  const initials = (name || '').split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
  return <div className="avatar">{initials}</div>;
}

const ACTIVITY_STATUS = {
  CIORNA: ['Ciorna', 'gray'],
  PUBLICATA: ['Publicata', 'green'],
  FINALIZATA: ['Finalizata', 'violet'],
  ANULATA: ['Anulata', 'red'],
};

export function ActivityStatus({ activity }) {
  if (activity.inProgress) return <span className="status amber">In desfasurare</span>;
  const [label, color] = ACTIVITY_STATUS[activity.status] || [activity.status, 'gray'];
  return <span className={`status ${color}`}>{label}</span>;
}

/** Incarca date asincron, cu stare de loading/eroare si reincarcare manuala. */
export function useLoad(loader, deps = []) {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const run = useCallback(loader, deps);

  const reload = useCallback(async () => {
    setLoading(true);
    try {
      setData(await run());
      setError(null);
    } catch (e) {
      setError(e);
    } finally {
      setLoading(false);
    }
  }, [run]);

  useEffect(() => { reload(); }, [reload]);
  return { data, setData, error, loading, reload };
}
