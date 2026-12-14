-- Date de referinta: cauze, insigne, parametri impliciti de gamification (Raport proiectare 3.2)

INSERT INTO cauze (nume, culoare) VALUES
    ('Mediu',      '#16A34A'),
    ('Educatie',   '#2563EB'),
    ('Animale',    '#EA580C'),
    ('Comunitate', '#9333EA'),
    ('Cultura',    '#DB2777'),
    ('Sport',      '#0891B2');

-- Bronz (5 ore), Argint (15 ore), Aur (30 ore) pentru fiecare cauza
INSERT INTO insigne (cauza_id, nume, descriere, treapta, prag_ore)
SELECT c.id, c.nume || ' - ' || t.eticheta,
       'Ai acumulat ' || t.prag || ' ore confirmate pe cauza ' || c.nume || '.',
       t.treapta, t.prag
FROM cauze c
CROSS JOIN (VALUES ('BRONZ', 'Bronz', 5), ('ARGINT', 'Argint', 15), ('AUR', 'Aur', 30)) AS t(treapta, eticheta, prag);

-- Insigna speciala Explorer: cel putin 3 cauze diferite, cu cel putin o ora pe fiecare
INSERT INTO insigne (cauza_id, nume, descriere, treapta, prag_ore)
VALUES (NULL, 'Explorer', 'Ai contribuit la cel putin 3 cauze diferite.', 'SPECIALA', 1);

INSERT INTO setari_gamification (id, xp_per_ora, bonus_cauza_noua,
    multiplicator_2_sapt, multiplicator_3_sapt, multiplicator_4_sapt, multiplicator_5_sapt,
    prag_certificat_ore, explorer_min_cauze, explorer_min_ore)
VALUES (1, 10, 20, 1.10, 1.20, 1.30, 1.50, 30, 3, 1);

-- Vacante universitare (configurabile de administrator)
INSERT INTO vacante (nume, data_start, data_sfarsit) VALUES
    ('Sarbatori de iarna 2026-2027', DATE '2026-12-21', DATE '2027-01-10'),
    ('Vacanta de vara 2027',         DATE '2027-07-01', DATE '2027-09-30');
