# IMPACT XP

Platformă web de voluntariat cu confirmarea prezenței prin cod QR și gamification (XP, niveluri, insigne).
Proiect Ingineria Programării, Echipa 18. Planificarea pe sprinturi: [docs/SPRINTURI.md](docs/SPRINTURI.md).

Tehnologii: Java 21 + Spring Boot, React + Vite, PostgreSQL 16.

## Ce trebuie instalat

- Git
- JDK 21 sau mai nou (merge și cel descărcat din IntelliJ)
- PostgreSQL 16
- Node.js 20 sau mai nou

## Luarea proiectului

```powershell
git clone https://github.com/aachuu1/IP_Proiect.git
cd IP_Proiect
```

## Rulare

**1. Baza de date** (o singură dată), din pgAdmin, logat ca `postgres`:

```sql
CREATE USER impactxp WITH PASSWORD 'impactxp';
CREATE DATABASE impactxp OWNER impactxp ENCODING 'UTF8';
```

**2. Backend**, într-un terminal:

```powershell
cd backend
$env:JAVA_HOME = "C:\cale\catre\jdk"
.\mvnw.cmd spring-boot:run
```

`JAVA_HOME` este folderul JDK-ului (cel care conține `bin\java.exe`). Backend-ul e gata când apare
`Started ImpactXpApplication`. Tabelele și datele demo se creează automat.

**3. Frontend**, într-un al doilea terminal:

```powershell
cd frontend
npm install
npm run dev
```

Aplicația: http://localhost:5173

## Conturi demo

Parola pentru toate: `Parola123!`

| Rol | Email |
|---|---|
| Administrator | admin@impactxp.ro |
| Organizator (ASMI) | asmi@impactxp.ro |
| Voluntar, cu două activități confirmate (streak) | andreea@s.unibuc.ro |
| Voluntar, cu check-in la colectă | mihai@s.unibuc.ro |
| Voluntar, a stat la colectă exact minimul de 15 minute (se poate confirma) | daria@s.unibuc.ro |
| Voluntar, înscris la colectă, fără scanare | ioana@s.unibuc.ro |
| Voluntar cu cerere de organizator ASMI în așteptare | elena@asmi.ro |
| Voluntar cu cerere de organizator respinsă, de retrimis | bianca@s.unibuc.ro |
| Voluntar cu profil complet (34 de ore, nivel 4, insigne) | bertram1@s.unibuc.ro |
| Voluntar nou, fără activități; înscris și scanat pe loc la colectă, iese cu durată insuficientă | vlad@s.unibuc.ro |

Activitatea „Colecta de alimente” începe cu 20 de minute înainte de pornirea backend-ului și durează 3 ore,
ca să se poată genera codul QR și confirma prezențele.
„Seara de teatru pentru copii” are un singur loc liber, pentru mesajul „Nu mai sunt locuri”.

Datele demo se creează doar pe o bază de date goală. Pentru a le reface (de exemplu înainte de prezentare),
se oprește backend-ul, se rulează în pgAdmin:

```sql
DROP DATABASE impactxp;
CREATE DATABASE impactxp OWNER impactxp ENCODING 'UTF8';
```

și se pornește din nou backend-ul.
