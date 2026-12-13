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

// ore cu virgula, ex: "3,5 h"
export function fmtHours(value) {
  if (value === null || value === undefined) return '-';
  return String(Number(value)).replace('.', ',') + ' h';
}
