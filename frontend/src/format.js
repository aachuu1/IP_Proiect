const DAYS = ['Dum', 'Lun', 'Mar', 'Mie', 'Joi', 'Vin', 'Sam'];
const MONTHS = ['ian', 'feb', 'mar', 'apr', 'mai', 'iun', 'iul', 'aug', 'sep', 'oct', 'nov', 'dec'];

const pad = (n) => String(n).padStart(2, '0');

export function fmtDateTime(iso) {
  if (!iso) return '-';
  const d = new Date(iso);
  return `${DAYS[d.getDay()]}, ${d.getDate()} ${MONTHS[d.getMonth()]} · ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function fmtDate(iso) {
  if (!iso) return '-';
  const d = new Date(iso);
  return `${d.getDate()} ${MONTHS[d.getMonth()]} ${d.getFullYear()}`;
}

export function fmtTime(iso) {
  if (!iso) return '-';
  const d = new Date(iso);
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function fmtRange(start, end) {
  return `${fmtDateTime(start)} – ${fmtTime(end)}`;
}

/** Valoare pentru <input type="datetime-local"> din ISO local (fara fus orar). */
export function toInputValue(iso) {
  if (!iso) return '';
  return iso.slice(0, 16);
}

export function fmtHours(h) {
  if (h === null || h === undefined) return '-';
  const n = Number(h);
  const hours = Math.floor(n);
  const minutes = Math.round((n - hours) * 60);
  if (hours === 0) return `${minutes}m`;
  return minutes ? `${hours}h ${pad(minutes)}m` : `${hours}h`;
}

export function initials(name = '') {
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
}
