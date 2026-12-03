-- IMPACT XP - schema relationala
-- Tabelele 1-9 urmeaza diagrama E/R din Raportul de proiectare (Figura 1).
-- Tabelele 10-13 sunt completari propuse (notificari, configurare gamification,
-- vacante universitare, jurnal de audit), mentionate in raport la 3.1.6, 3.2.1, 8.2.

-- 1. utilizatori
CREATE TABLE utilizatori (
    id            SERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    parola_hash   VARCHAR(255) NOT NULL,
    nume          VARCHAR(150) NOT NULL,
    rol           VARCHAR(20)  NOT NULL DEFAULT 'VOLUNTAR'
                  CHECK (rol IN ('VOLUNTAR', 'ORGANIZATOR', 'ADMIN')),
    xp_total      INTEGER      NOT NULL DEFAULT 0 CHECK (xp_total >= 0),
    nivel         INTEGER      NOT NULL DEFAULT 0 CHECK (nivel >= 0),
    acord_gdpr    BOOLEAN      NOT NULL,
    activ         BOOLEAN      NOT NULL DEFAULT TRUE,
    data_creare   TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT chk_acord_gdpr CHECK (acord_gdpr = TRUE)
);

-- 2. organizatii (cererea de cont organizator; un utilizator are cel mult o organizatie)
CREATE TABLE organizatii (
    id                   SERIAL PRIMARY KEY,
    utilizator_id        INTEGER      NOT NULL UNIQUE REFERENCES utilizatori(id) ON DELETE CASCADE,
    nume                 VARCHAR(150) NOT NULL,
    descriere            TEXT,
    dovada_apartenenta   TEXT         NOT NULL,
    status_aprobare      VARCHAR(20)  NOT NULL DEFAULT 'IN_ASTEPTARE'
                         CHECK (status_aprobare IN ('IN_ASTEPTARE', 'APROBATA', 'RESPINSA', 'REVOCATA')),
    data_cerere          TIMESTAMP    NOT NULL DEFAULT now()
);

-- 3. cauze
CREATE TABLE cauze (
    id       SERIAL PRIMARY KEY,
    nume     VARCHAR(60) NOT NULL UNIQUE,
    culoare  VARCHAR(7)  NOT NULL
);

-- 4. activitati
CREATE TABLE activitati (
    id              SERIAL PRIMARY KEY,
    organizatie_id  INTEGER      NOT NULL REFERENCES organizatii(id),
    cauza_id        INTEGER      NOT NULL REFERENCES cauze(id),
    titlu           VARCHAR(200) NOT NULL,
    descriere       TEXT         NOT NULL,
    data_start      TIMESTAMP    NOT NULL,
    data_sfarsit    TIMESTAMP    NOT NULL,
    locatie         VARCHAR(255) NOT NULL,
    nr_locuri       INTEGER      NOT NULL CHECK (nr_locuri > 0),
    cerinte         TEXT,
    contact         VARCHAR(255),
    status          VARCHAR(20)  NOT NULL DEFAULT 'CIORNA'
                    CHECK (status IN ('CIORNA', 'PUBLICATA', 'FINALIZATA', 'ANULATA')),
    data_creare     TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT chk_interval CHECK (data_sfarsit > data_start)
);
CREATE INDEX idx_activitati_status ON activitati(status);
CREATE INDEX idx_activitati_cauza ON activitati(cauza_id);

-- 5. insigne (cauza_id NULL pentru insigna speciala Explorer)
CREATE TABLE insigne (
    id         SERIAL PRIMARY KEY,
    cauza_id   INTEGER      REFERENCES cauze(id),
    nume       VARCHAR(100) NOT NULL,
    descriere  TEXT,
    treapta    VARCHAR(20)  NOT NULL CHECK (treapta IN ('BRONZ', 'ARGINT', 'AUR', 'SPECIALA')),
    prag_ore   NUMERIC(6,2) NOT NULL CHECK (prag_ore >= 0),
    CONSTRAINT uq_insigna_cauza_treapta UNIQUE (cauza_id, treapta)
);

-- 6. utilizatori_insigne
CREATE TABLE utilizatori_insigne (
    utilizator_id  INTEGER   NOT NULL REFERENCES utilizatori(id) ON DELETE CASCADE,
    insigna_id     INTEGER   NOT NULL REFERENCES insigne(id),
    data_obtinere  TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (utilizator_id, insigna_id)
);

-- 7. inscrieri (o singura inscriere per voluntar si activitate)
CREATE TABLE inscrieri (
    id              SERIAL PRIMARY KEY,
    utilizator_id   INTEGER     NOT NULL REFERENCES utilizatori(id) ON DELETE CASCADE,
    activitate_id   INTEGER     NOT NULL REFERENCES activitati(id),
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVA' CHECK (status IN ('ACTIVA', 'ANULATA')),
    data_inscriere  TIMESTAMP   NOT NULL DEFAULT now(),
    CONSTRAINT uq_inscriere UNIQUE (utilizator_id, activitate_id)
);
CREATE INDEX idx_inscrieri_activitate ON inscrieri(activitate_id);

-- 8. prezente (o prezenta per inscriere)
--    status si xp_acordat sunt completari: starea fluxului de confirmare si
--    XP-ul acordat, pentru a preveni acordarea repetata a recompensei.
CREATE TABLE prezente (
    id                  SERIAL PRIMARY KEY,
    inscriere_id        INTEGER      NOT NULL UNIQUE REFERENCES inscrieri(id) ON DELETE CASCADE,
    check_in_time       TIMESTAMP,
    check_out_time      TIMESTAMP,
    ore_confirmate      NUMERIC(5,2),
    confirmat           BOOLEAN      NOT NULL DEFAULT FALSE,
    data_confirmare     TIMESTAMP,
    tip_inregistrare    VARCHAR(20)  NOT NULL CHECK (tip_inregistrare IN ('QR', 'COD_SCURT', 'MANUAL')),
    status              VARCHAR(25)  NOT NULL DEFAULT 'IN_CURS'
                        CHECK (status IN ('IN_CURS', 'DE_VERIFICAT', 'DURATA_INSUFICIENTA', 'CONFIRMATA', 'RESPINSA')),
    xp_acordat          INTEGER      NOT NULL DEFAULT 0,
    CONSTRAINT chk_checkout_dupa_checkin CHECK (check_out_time IS NULL OR check_out_time >= check_in_time)
);

-- 9. coduri_qr
CREATE TABLE coduri_qr (
    id              SERIAL PRIMARY KEY,
    activitate_id   INTEGER     NOT NULL REFERENCES activitati(id),
    token           UUID        NOT NULL UNIQUE,
    cod_scurt       VARCHAR(6)  NOT NULL,
    data_generare   TIMESTAMP   NOT NULL DEFAULT now(),
    data_expirare   TIMESTAMP   NOT NULL,
    activ           BOOLEAN     NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_coduri_qr_activitate ON coduri_qr(activitate_id, activ);
CREATE INDEX idx_coduri_qr_cod_scurt ON coduri_qr(cod_scurt, activ);

-- 10. notificari (in aplicatie)
CREATE TABLE notificari (
    id             SERIAL PRIMARY KEY,
    utilizator_id  INTEGER      NOT NULL REFERENCES utilizatori(id) ON DELETE CASCADE,
    tip            VARCHAR(30)  NOT NULL,
    titlu          VARCHAR(200) NOT NULL,
    mesaj          TEXT         NOT NULL,
    citita         BOOLEAN      NOT NULL DEFAULT FALSE,
    data_creare    TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_notificari_utilizator ON notificari(utilizator_id, data_creare DESC);

-- 11. setari_gamification (un singur rand; valorile sunt configurabile, nu hardcodate)
CREATE TABLE setari_gamification (
    id                     INTEGER      PRIMARY KEY CHECK (id = 1),
    xp_per_ora             INTEGER      NOT NULL,
    bonus_cauza_noua       INTEGER      NOT NULL,
    multiplicator_2_sapt   NUMERIC(4,2) NOT NULL,
    multiplicator_3_sapt   NUMERIC(4,2) NOT NULL,
    multiplicator_4_sapt   NUMERIC(4,2) NOT NULL,
    multiplicator_5_sapt   NUMERIC(4,2) NOT NULL,
    prag_certificat_ore    NUMERIC(6,2) NOT NULL,
    explorer_min_cauze     INTEGER      NOT NULL,
    explorer_min_ore       NUMERIC(6,2) NOT NULL
);

-- 12. vacante (suspenda streak-ul fara reset)
CREATE TABLE vacante (
    id           SERIAL PRIMARY KEY,
    nume         VARCHAR(100) NOT NULL,
    data_start   DATE         NOT NULL,
    data_sfarsit DATE         NOT NULL,
    CONSTRAINT chk_vacanta CHECK (data_sfarsit >= data_start)
);

-- 13. jurnal_audit (toate actiunile sunt logate cu timestamp - raport 3.1.6)
CREATE TABLE jurnal_audit (
    id             BIGSERIAL PRIMARY KEY,
    utilizator_id  INTEGER     REFERENCES utilizatori(id) ON DELETE SET NULL,
    actiune        VARCHAR(50) NOT NULL,
    entitate       VARCHAR(50) NOT NULL,
    entitate_id    INTEGER,
    detalii        TEXT,
    data_actiune   TIMESTAMP   NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_entitate ON jurnal_audit(entitate, entitate_id);
