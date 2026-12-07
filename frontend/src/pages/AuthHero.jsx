// partea din stanga a paginilor de login si inregistrare
export default function AuthHero() {
  return (
    <div className="auth-hero">
      <div className="brand">
        <div className="brand-mark">IX</div>
        <div>IMPACT <span className="xp">XP</span><small>Fapte bune, impact real.</small></div>
      </div>
      <div className="pill">Comunitatea ASMI · Universitatea din Bucuresti</div>
      <h1>Timpul tau<br />schimba<br /><span>lucruri reale.</span></h1>
      <p style={{ color: '#cfd8cf', maxWidth: 440 }}>
        Descopera activitati, confirma-ti prezenta si transforma fiecare ora de voluntariat in experienta si impact verificat.
      </p>
    </div>
  );
}
