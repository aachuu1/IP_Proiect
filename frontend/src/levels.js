// texte pentru niveluri, prezente si insigne

const TITLES = [
  'Nou venit',
  'Voluntar curios',
  'Mana de ajutor',
  'Sprijin de baza',
  'Agent al schimbarii',
  'Promotor de bine',
  'Lider comunitar',
  'Constructor de impact',
];

export function levelTitle(level) {
  return TITLES[Math.min(level, TITLES.length - 1)];
}

// eticheta si culoarea pentru fiecare stare a prezentei
export const ATTENDANCE_STATUS = {
  IN_CURS: ['Check-in', 'green'],
  DE_VERIFICAT: ['De verificat', 'violet'],
  DURATA_INSUFICIENTA: ['Durata insuficienta', 'amber'],
  CONFIRMATA: ['Confirmata', 'green'],
  RESPINSA: ['Respinsa', 'red'],
};

export const TIER_LABEL = { BRONZ: 'Bronz', ARGINT: 'Argint', AUR: 'Aur', SPECIALA: 'Speciala' };

export const REGISTRATION_LABEL = { QR: 'QR', COD_SCURT: 'Cod scurt', MANUAL: 'Manual' };
