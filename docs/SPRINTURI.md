# IMPACT XP - Planificarea demo-ului pe sprinturi

Scenariul demo: **o activitate ASMI, de la publicare până la recompense**, cu interacțiunea voluntar - organizator.
Rolurile din demo: **voluntar** (înscriere + scanare/progres), **organizator** (creare + QR/confirmare),
**administrator** (doar aprobarea organizatorilor).

Planificarea urmează Raportul de planificare inițială al echipei 16: EPIC-ul „Flux funcțional de voluntariat”
(18 noiembrie - 18 decembrie 2026) are **trei sprinturi** de aproximativ 10 zile. Fiecare sprint se încheie cu
Code Freeze în ziua dinaintea review-ului, review și retrospectivă. Sprinturile 1 și 2 sunt livrate împreună
(branch `sprint-1-2`), sprintul 3 separat (branch `sprint-3`).
Codurile SA/SP/C/T sunt cele din tabelul 3.3 al raportului echipei 16.

---

## SPRINT 1 - Acces și fundația aplicației

**Interval:** 18 - 27 noiembrie 2026 · **Code Freeze:** 26 noiembrie · **Review și retrospectivă:** 27 noiembrie

**Scop:** conturi, acces în siguranță și aprobarea organizatorilor; arhitectura și baza de date.

| Funcționalitate demo | Specificații | Componente |
|---|---|---|
| Înregistrare cu acord GDPR obligatoriu, autentificare JWT, navigare după rol | SA01, SA02, SA03, SA36, SP03 | C01, T02 |
| Cerere cont organizator la înregistrare, aprobare/respingere de admin, retrimitere, revocare | SA17, SA26, SA46, SP04 | C02, T02 |
| Arhitectură 3 straturi, PostgreSQL + Flyway, notificări în aplicație (aprobare cont) | SA41, SP01, SP02 | C18, D01 |

**Rezultat demonstrabil (Review):** înregistrare voluntar cu GDPR, autentificare și navigare după rol;
cerere de organizator, pe care adminul o aprobă sau o respinge, iar rolul se activează; acces interzis rolurilor neautorizate.

---

## SPRINT 2 - Activități, înscrieri și generare QR

**Interval:** 28 noiembrie - 7 decembrie 2026 · **Code Freeze:** 6 decembrie · **Review și retrospectivă:** 7 decembrie

**Scop:** organizatorul aprobat publică o activitate, voluntarul o găsește și se înscrie, iar la fața locului
organizatorul afișează un cod QR care se regenerează la 60 de secunde.

| Funcționalitate demo | Specificații | Componente |
|---|---|---|
| Creare activitate (ciornă sau publicare), editare, anulare | SA18, SA19, SA35 | C03, T03 |
| Listă activități cu căutare (titlu/organizator), filtre cauză și locuri libere, pagină detalii | SA05, SA06 | C03, T03 |
| Înscriere cu limită de locuri (atomic, fără duble), anulare înscriere, listă înscriși | SA07, SA08, SA20, SP05 | C04, T03 |
| Generare QR (UUID v4, TTL 60 s, invalidarea celui anterior, polling 5 s, ZXing) + cod scurt de 6 caractere afișat sub QR | SA21, SP06 | L01, A01, C05, T04 |

**Rezultat demonstrabil (Review):** organizatorul ASMI creează și publică activitatea; voluntarul o găsește prin
filtre, vede detaliile și se înscrie (locurile scad); organizatorul deschide pagina „Activitate live” și generează
QR-ul, care se schimbă automat la fiecare 60 s, cu cod scurt dedesubt.

---

## SPRINT 3 - Prezență și gamification

**Interval:** 8 - 18 decembrie 2026 · **Code Freeze:** 15 decembrie · **Review EPIC:** 16 decembrie ·
**Retrospectivă:** 17-18 decembrie

**Scop:** închiderea scenariului: check-in/check-out prin QR sau cod scurt, confirmarea finală de către
organizator și recunoașterea contribuției prin XP, niveluri și insigne.

| Funcționalitate demo | Specificații | Componente |
|---|---|---|
| Scanare QR din browser (html5-qrcode) pentru check-in și check-out; erori specifice (cod expirat, neînscris, check-in duplicat, check-out fără check-in) | SA09, SA10, SP07 | C05, C06, T04 |
| Cod scurt ca alternativă la scanare, validat cu aceeași logică | SA33, SP09 | C17, T04 |
| Calculul duratei din timestamp-uri de server; marcaj „durată insuficientă” sub 15 min | SP08 | C06, T04 |
| Confirmarea prezențelor de către organizator: confirmă / respinge / adaugă manual / corectează / confirmă toți; audit | SA22, SA23, SP08 | C06, C17, T04 |
| XP = (ore x 10 + bonus 20 la cauză nouă) x multiplicator streak (1,1 / 1,2 / 1,3 / 1,5), vacanțe care suspendă streak-ul | SA12, SA39, SA45, SP10, SP13 | A02, C07, C09, T05 |
| Niveluri: prag(n) = 50·n·(n+1)/2, level-up pe mai multe niveluri deodată | SA12, SP11 | C07, T05 |
| Insigne pe cauze Bronz/Argint/Aur (5/15/30 h) + Explorer (cel puțin 3 cauze cu cel puțin 1 h) | SA13, SP12 | C08, T05 |
| Profil voluntar: istoric, ore confirmate, XP, nivel, insigne, progres certificat; notificări (XP, nivel, insignă) | SA11, SA44 | C07, C16 |

**Rezultat demonstrabil (Review EPIC):** cu trei roluri - cont aprobat, publicare, înscriere, QR la sosire
și plecare (inclusiv cod scurt), confirmarea organizatorului (inclusiv un caz „durată insuficientă” și unul
adăugat manual), apoi actualizarea profilului: XP cu bonus, nivel nou, insignă, notificări.
Se verifică refuzul unui cod expirat și al unui check-in duplicat.

---

## Rămâne pentru sprinturile 4-5 (după vacanța de iarnă)

Configurarea gamification din interfața de admin (C13; parametrii sunt deja în tabela `setari_gamification`),
statistici și rata de revenire (C10), gestionarea conturilor și moderare (C11, C12), certificat PDF cu
verificare publică (C14), feedback (C15), e-mail SMTP (C16 extins), deployment HTTPS (D02, D03).
