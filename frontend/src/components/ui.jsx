// componente mici folosite in mai multe pagini

export function ErrorBox({ error }) {
  if (!error) return null;
  return <div className="alert error">{error.message}</div>;
}

// mesajul de eroare pentru un camp din formular (vine de la validarea din backend)
export function FieldError({ error, name }) {
  if (!error || !error.fields || !error.fields[name]) return null;
  return <span className="field-error">{error.fields[name]}</span>;
}

export function Spinner() {
  return <div className="spinner">Se incarca...</div>;
}

export function CauseTag({ cause }) {
  if (!cause) return null;
  return (
    <span className="tag" style={{ background: cause.color + '1A', color: cause.color }}>
      {cause.name}
    </span>
  );
}

export function Avatar({ name }) {
  const parts = (name || '').split(' ').filter((p) => p);
  const initials = parts.slice(0, 2).map((p) => p[0].toUpperCase()).join('');
  return <div className="avatar">{initials}</div>;
}

const STATUS_LABELS = {
  CIORNA: ['Ciorna', 'gray'],
  PUBLICATA: ['Publicata', 'green'],
  FINALIZATA: ['Finalizata', 'violet'],
  ANULATA: ['Anulata', 'red'],
};

export function ActivityStatus({ activity }) {
  if (activity.inProgress) {
    return <span className="status amber">In desfasurare</span>;
  }
  const [label, color] = STATUS_LABELS[activity.status];
  return <span className={'status ' + color}>{label}</span>;
}
