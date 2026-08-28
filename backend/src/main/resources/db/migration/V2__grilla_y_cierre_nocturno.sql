-- Paso 1 (grilla): slug público por complejo, anticipación configurable por complejo,
-- cierre que cruza medianoche y franjas de precio que llegan hasta "fin del día".
-- Ver docs/seed/datos-complejos-mdq.md (decisión pendiente, opción 2 elegida).

-- ===================== Complejo =====================

ALTER TABLE complejo
  ADD COLUMN slug                 VARCHAR(80) NULL     AFTER nombre,
  ADD COLUMN dias_anticipacion    SMALLINT    NOT NULL DEFAULT 14 AFTER duracion_turno_min,
  ADD COLUMN cierre_dia_siguiente BOOLEAN     NOT NULL DEFAULT FALSE AFTER hora_cierre;

-- Backfill determinístico para complejos ya existentes (seed previo a este paso): complejo-{id}.
UPDATE complejo SET slug = CONCAT('complejo-', id) WHERE slug IS NULL;

ALTER TABLE complejo
  MODIFY COLUMN slug VARCHAR(80) NOT NULL,
  ADD CONSTRAINT uk_complejo_slug UNIQUE (slug);

-- El horario ya no exige hora_cierre > hora_apertura cuando el cierre cae al día siguiente
-- (ej. apertura 08:00, cierre 00:30): en ese caso hora_cierre se interpreta como una hora
-- del día siguiente a aquel en que arrancó la jornada.
ALTER TABLE complejo
  DROP CHECK ck_complejo_horario,
  ADD CONSTRAINT ck_complejo_horario CHECK (
    cierre_dia_siguiente = TRUE OR hora_cierre > hora_apertura
  );

-- ===================== Precio franja =====================
-- hora_hasta = '00:00' es un valor especial: "hasta el fin del día" (medianoche real, no una
-- franja de 0 minutos). Necesario para complejos con cierre nocturno, donde la última franja
-- de precio del día llega hasta el cierre real y no hasta un hora_hasta anterior a hora_desde.
ALTER TABLE precio_franja
  DROP CHECK ck_precio_rango,
  ADD CONSTRAINT ck_precio_rango CHECK (
    hora_hasta > hora_desde OR hora_hasta = '00:00:00'
  );
