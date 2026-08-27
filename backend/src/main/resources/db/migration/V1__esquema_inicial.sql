-- Esquema inicial del Paso 0 (ver especificación del arquitecto, docs/PLAN.md sección 3).
-- Todas las tablas: InnoDB + utf8mb4 (soporte completo de caracteres) + collation por defecto de MySQL 8.

CREATE TABLE complejo (
  id                 BIGINT       NOT NULL AUTO_INCREMENT,
  nombre             VARCHAR(120) NOT NULL,
  direccion          VARCHAR(200) NOT NULL,
  zona               VARCHAR(80)  NOT NULL,
  telefono           VARCHAR(30)      NULL,
  hora_apertura      TIME         NOT NULL,
  hora_cierre        TIME         NOT NULL,
  duracion_turno_min SMALLINT     NOT NULL,
  activo             BOOLEAN      NOT NULL DEFAULT TRUE,
  creado_en          DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT ck_complejo_horario  CHECK (hora_cierre > hora_apertura),
  CONSTRAINT ck_complejo_duracion CHECK (duracion_turno_min IN (60, 90))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE cancha (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  complejo_id BIGINT       NOT NULL,
  nombre      VARCHAR(60)  NOT NULL,
  techada     BOOLEAN      NOT NULL DEFAULT FALSE,
  activa      BOOLEAN      NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  UNIQUE KEY uk_cancha_complejo_nombre (complejo_id, nombre),
  CONSTRAINT fk_cancha_complejo FOREIGN KEY (complejo_id) REFERENCES complejo (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE precio_franja (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  cancha_id  BIGINT        NOT NULL,
  dia_semana TINYINT       NOT NULL,   -- ISO-8601: 1=lunes .. 7=domingo
  hora_desde TIME          NOT NULL,
  hora_hasta TIME          NOT NULL,
  precio     DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_precio_cancha_dia_desde (cancha_id, dia_semana, hora_desde),
  CONSTRAINT fk_precio_cancha FOREIGN KEY (cancha_id) REFERENCES cancha (id),
  CONSTRAINT ck_precio_dia    CHECK (dia_semana BETWEEN 1 AND 7),
  CONSTRAINT ck_precio_rango  CHECK (hora_hasta > hora_desde),
  CONSTRAINT ck_precio_monto  CHECK (precio >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE turno (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  cancha_id   BIGINT        NOT NULL,
  complejo_id BIGINT        NOT NULL,  -- denormalizado a propósito: evita el join en la grilla por complejo+fecha
  inicio      DATETIME      NOT NULL,
  fin         DATETIME      NOT NULL,
  estado      VARCHAR(12)   NOT NULL,
  precio      DECIMAL(10,2) NOT NULL,  -- congelado al generar el turno
  version     BIGINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_turno_cancha_inicio  (cancha_id, inicio),
  KEY         ix_turno_complejo_dia  (complejo_id, inicio, estado),
  KEY         ix_turno_cancha_estado (cancha_id, estado, inicio),
  CONSTRAINT fk_turno_cancha   FOREIGN KEY (cancha_id)   REFERENCES cancha (id),
  CONSTRAINT fk_turno_complejo FOREIGN KEY (complejo_id) REFERENCES complejo (id),
  CONSTRAINT ck_turno_estado   CHECK (estado IN ('LIBRE','RESERVADO','BLOQUEADO')),
  CONSTRAINT ck_turno_rango    CHECK (fin > inicio),
  CONSTRAINT ck_turno_precio   CHECK (precio >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE jugador (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  google_sub VARCHAR(64)  NOT NULL,
  nombre     VARCHAR(120) NOT NULL,
  email      VARCHAR(180) NOT NULL,
  telefono   VARCHAR(30)      NULL,
  strikes    INT          NOT NULL DEFAULT 0,
  creado_en  DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_jugador_google_sub (google_sub),
  UNIQUE KEY uk_jugador_email      (email),
  CONSTRAINT ck_jugador_strikes CHECK (strikes >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE administrador (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  jugador_id  BIGINT      NOT NULL,
  complejo_id BIGINT      NOT NULL,
  creado_en   DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_jugador_complejo (jugador_id, complejo_id),
  CONSTRAINT fk_admin_jugador  FOREIGN KEY (jugador_id)  REFERENCES jugador (id),
  CONSTRAINT fk_admin_complejo FOREIGN KEY (complejo_id) REFERENCES complejo (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE reserva (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  turno_id     BIGINT        NOT NULL,
  jugador_id   BIGINT        NOT NULL,
  estado       VARCHAR(12)   NOT NULL,
  precio       DECIMAL(10,2) NOT NULL,
  creada_en    DATETIME(6)   NOT NULL,
  cancelada_en DATETIME(6)       NULL,
  -- Columna generada: nunca la escribe la aplicación. Así el índice único de abajo
  -- no depende de que el código se acuerde de mantenerla sincronizada con "estado".
  activa       TINYINT(1) AS (CASE WHEN estado = 'CONFIRMADA' THEN 1 ELSE NULL END) STORED,
  PRIMARY KEY (id),
  -- Red 3 del anti doble reserva: MySQL permite múltiples NULL en un índice único,
  -- así que las reservas canceladas (activa = NULL) nunca chocan entre sí ni bloquean una nueva.
  UNIQUE KEY uk_reserva_turno_activa (turno_id, activa),
  KEY         ix_reserva_jugador     (jugador_id, creada_en),
  CONSTRAINT fk_reserva_turno   FOREIGN KEY (turno_id)   REFERENCES turno (id),
  CONSTRAINT fk_reserva_jugador FOREIGN KEY (jugador_id) REFERENCES jugador (id),
  CONSTRAINT ck_reserva_estado  CHECK (estado IN ('CONFIRMADA','CANCELADA','AUSENTE')),
  CONSTRAINT ck_reserva_cancel  CHECK (estado = 'CONFIRMADA' OR cancelada_en IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Se crea en el Paso 0 pero no se usa todavía (aplicar bloqueos a turnos es Paso 6).
-- Está ahora para no tener que migrar el esquema dos veces.
CREATE TABLE bloqueo (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  complejo_id    BIGINT       NOT NULL,
  cancha_id      BIGINT           NULL,   -- NULL = complejo entero
  tipo           VARCHAR(12)  NOT NULL,   -- PUNTUAL | RECURRENTE
  desde          DATETIME         NULL,   -- PUNTUAL
  hasta          DATETIME         NULL,   -- PUNTUAL
  dia_semana     TINYINT          NULL,   -- RECURRENTE
  hora_desde     TIME             NULL,
  hora_hasta     TIME             NULL,
  vigencia_desde DATE             NULL,
  vigencia_hasta DATE             NULL,
  motivo         VARCHAR(200) NOT NULL,
  creado_en      DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY ix_bloqueo_complejo (complejo_id, tipo),
  KEY ix_bloqueo_cancha   (cancha_id, tipo),
  CONSTRAINT fk_bloqueo_complejo FOREIGN KEY (complejo_id) REFERENCES complejo (id),
  CONSTRAINT fk_bloqueo_cancha   FOREIGN KEY (cancha_id)   REFERENCES cancha (id),
  CONSTRAINT ck_bloqueo_tipo CHECK (
    (tipo = 'PUNTUAL'    AND desde IS NOT NULL AND hasta > desde AND dia_semana IS NULL)
 OR (tipo = 'RECURRENTE' AND dia_semana BETWEEN 1 AND 7 AND hora_hasta > hora_desde AND desde IS NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
