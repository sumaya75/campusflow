-- SP-24: Migration bestehender Raumsperren
-- Nach Erstellung der Tabelle durch Hibernate ausfuehren.
-- Das Skript kann mehrfach ausgefuehrt werden.

BEGIN;

INSERT INTO raum_sperrzeitraeume
    (raum_id, sperr_von, sperr_bis, position)
SELECT id, sperr_von, sperr_bis, 0
FROM raeume
WHERE status = 'GESPERRT'
  AND sperr_von IS NOT NULL
  AND sperr_bis IS NOT NULL
  AND sperr_von < sperr_bis
  AND NOT EXISTS (
      SELECT 1
      FROM raum_sperrzeitraeume s
      WHERE s.raum_id = raeume.id
  );

COMMIT;
