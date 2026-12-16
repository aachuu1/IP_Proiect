// formatarea datelor calendaristice pentru afisare

const DAYS = ['Dum', 'Lun', 'Mar', 'Mie', 'Joi', 'Vin', 'Sam'];
const MONTHS = ['ian', 'feb', 'mar', 'apr', 'mai', 'iun', 'iul', 'aug', 'sep', 'oct', 'nov', 'dec'];

function twoDigits(n) {
  return n < 10 ? '0' + n : '' + n;
}

export function fmtTime(value) {
  if (!value) return '-';
  const d = new Date(value);
  return twoDigits(d.getHours()) + ':' + twoDigits(d.getMinutes());
}

// ex: "Sam, 12 dec · 09:00"
export function fmtDateTime(value) {
  if (!value) return '-';
  const d = new Date(value);
  return DAYS[d.getDay()] + ', ' + d.getDate() + ' ' + MONTHS[d.getMonth()] + ' · ' + fmtTime(value);
}

// pentru <input type="datetime-local"> avem nevoie de forma "2026-12-12T09:00"
export function toInputValue(value) {
  if (!value) return '';
  return value.slice(0, 16);
}

// ore confirmate, ex: "3,5 h"; sub o ora in minute, ex: "15 min"
export function fmtHours(value) {
  if (value === null || value === undefined) return '-';
  const hours = Number(value);
  if (hours > 0 && hours < 1) return fmtDuration(hours);
  return String(hours).replace('.', ',') + ' h';
}

// durata dintre sosire si plecare (primita in ore), ex: "8 min", "2 h 10 min"
export function fmtDuration(value) {
  if (value === null || value === undefined) return '-';
  const total = Math.round(Number(value) * 60);
  if (total === 0) return 'sub 1 min';
  const hours = Math.floor(total / 60);
  const minutes = total % 60;
  if (hours === 0) return minutes + ' min';
  return hours + ' h' + (minutes > 0 ? ' ' + minutes + ' min' : '');
}
